package com.example.borrowback

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

// Each record holds the details of one item that was loaned out.
data class LoanRecord(
    val id: String,
    val item: String,
    val borrower: String,
    val date: String,
    val returned: Boolean
)

class LoanStore(context: Context) {

    // SharedPreferences keeps our small list saved on this device.
    private val preferences = context.getSharedPreferences(
        "borrow_back_data",
        Context.MODE_PRIVATE
    )

    fun loadLoans(): List<LoanRecord> {
        val savedText = preferences.getString("loans", "[]") ?: "[]"
        val savedLoans = JSONArray(savedText)
        val loans = mutableListOf<LoanRecord>()

        // Turn each saved JSON entry back into a loan record.
        for (index in 0 until savedLoans.length()) {
            val entry = savedLoans.getJSONObject(index)
            loans.add(
                LoanRecord(
                    id = entry.getString("id"),
                    item = entry.getString("item"),
                    borrower = entry.getString("borrower"),
                    date = entry.getString("date"),
                    returned = entry.getBoolean("returned")
                )
            )
        }

        return loans
    }

    fun addLoan(item: String, borrower: String, date: String) {
        val loans = loadLoans().toMutableList()

        // A unique ID lets us return the correct item, even with duplicate names.
        loans.add(
            LoanRecord(
                id = UUID.randomUUID().toString(),
                item = item,
                borrower = borrower,
                date = date,
                returned = false
            )
        )
        saveLoans(loans)
    }

    fun markReturned(loanId: String) {
        // Change only the selected loan and keep its original details.
        val loans = loadLoans().map { loan ->
            if (loan.id == loanId) loan.copy(returned = true) else loan
        }
        saveLoans(loans)
    }

    private fun saveLoans(loans: List<LoanRecord>) {
        val savedLoans = JSONArray()

        for (loan in loans) {
            val entry = JSONObject()
            entry.put("id", loan.id)
            entry.put("item", loan.item)
            entry.put("borrower", loan.borrower)
            entry.put("date", loan.date)
            entry.put("returned", loan.returned)
            savedLoans.put(entry)
        }

        preferences.edit().putString("loans", savedLoans.toString()).apply()
    }
}