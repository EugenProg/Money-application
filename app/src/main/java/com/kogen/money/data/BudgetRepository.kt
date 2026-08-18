package com.kogen.money.data

import com.google.firebase.firestore.FirebaseFirestore
import com.kogen.money.domain.model.BudgetSettings
import com.kogen.money.domain.model.Expense
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kz.evko.kogen_di.annotations.KoGenComponent
import java.time.YearMonth
import java.time.ZoneId

/**
 * Всё хранилище бюджета — Cloud Firestore, ничего локально: настройки лежат в документе
 * users/{uid}, траты — в подколлекции users/{uid}/expenses. Firestore сам кеширует данные
 * оффлайн и синхронизирует при появлении сети, так что отдельный локальный кеш (Room и т.п.)
 * этому приложению не нужен.
 */
@KoGenComponent(singleton = true)
class BudgetRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private fun userDoc(uid: String) = firestore.collection("users").document(uid)
    private fun expensesCollection(uid: String) = userDoc(uid).collection("expenses")

    fun observeSettings(uid: String): Flow<BudgetSettings> = callbackFlow {
        val registration = userDoc(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObject(BudgetSettings::class.java) ?: BudgetSettings())
        }
        awaitClose { registration.remove() }
    }

    suspend fun saveSettings(uid: String, settings: BudgetSettings) {
        userDoc(uid).set(settings).await()
    }

    /** Живой список трат за месяц [yearMonth] (по локальному часовому поясу устройства). */
    fun observeExpenses(uid: String, yearMonth: YearMonth): Flow<List<Expense>> = callbackFlow {
        val zoneId = ZoneId.systemDefault()
        val monthStartMillis = yearMonth.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val nextMonthStartMillis = yearMonth.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

        val registration = expensesCollection(uid)
            .whereGreaterThanOrEqualTo("timestampMillis", monthStartMillis)
            .whereLessThan("timestampMillis", nextMonthStartMillis)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val expenses = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(Expense::class.java)?.copy(id = doc.id)
                }
                trySend(expenses)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addExpense(uid: String, amount: Long, note: String) {
        val expense = Expense(amount = amount, timestampMillis = System.currentTimeMillis(), note = note)
        expensesCollection(uid).add(expense).await()
    }

    suspend fun deleteExpense(uid: String, expenseId: String) {
        expensesCollection(uid).document(expenseId).delete().await()
    }
}
