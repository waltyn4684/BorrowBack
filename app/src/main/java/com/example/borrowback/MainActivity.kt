package com.example.borrowback

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Keep the content clear of the phone's system bars.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        findViewById<Button>(R.id.addLoanButton).setOnClickListener {
            startActivity(Intent(this, AddLoanActivity::class.java))
        }

        findViewById<Button>(R.id.viewReturnedButton).setOnClickListener {
            startActivity(Intent(this, ReturnedItemsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()

        // Refresh the list whenever we return from another screen.
        displayLoans()
    }

    private fun displayLoans() {
        val loanStore = LoanStore(this)
        val container = findViewById<LinearLayout>(R.id.loanListContainer)
        val activeLoans = loanStore.loadLoans().filter { !it.returned }

        // Replace the sample views with the actual saved records.
        container.removeAllViews()

        if (activeLoans.isEmpty()) {
            val message = TextView(this)
            message.text = "No items on loan. Tap Add Loan to get started."
            message.textSize = 16f
            message.setTextColor(android.graphics.Color.parseColor("#202B36"))
            container.addView(message)
            return
        }

        for (loan in activeLoans) {
            // Use one copy of item_loan.xml for each active loan.
            val loanView = layoutInflater.inflate(
                R.layout.item_loan,
                container,
                false
            )

            loanView.findViewById<TextView>(R.id.loanItemText).text = loan.item
            loanView.findViewById<TextView>(R.id.loanBorrowerText).text =
                "Borrower: ${loan.borrower}"
            loanView.findViewById<TextView>(R.id.loanDateText).text =
                "Date Logged: ${loan.date}"

            loanView.findViewById<Button>(R.id.loanReturnButton).setOnClickListener {
                // Update only the loan selected by its unique ID.
                loanStore.markReturned(loan.id)

                // Send its ID to the Returned Items screen.
                val intent = Intent(this, ReturnedItemsActivity::class.java)
                intent.putExtra("returned_loan_id", loan.id)
                startActivity(intent)
            }

            container.addView(loanView)
        }
    }
}