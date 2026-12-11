package com.example.borrowback

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ReturnedItemsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_returned_items)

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

        findViewById<Button>(R.id.backOnLoanButton).setOnClickListener {
            // Return to the existing main screen instead of opening another copy.
            finish()
        }

        val loans = LoanStore(this).loadLoans()
        val returnedLoans = loans.filter { it.returned }
        val container = findViewById<LinearLayout>(R.id.returnedListContainer)

        // Replace the mock-up's sample record with saved returned items.
        container.removeAllViews()

        if (returnedLoans.isEmpty()) {
            val message = TextView(this)
            message.text = "No returned items yet."
            message.textSize = 16f
            message.setTextColor(android.graphics.Color.parseColor("#202B36"))
            container.addView(message)
        }

        for (loan in returnedLoans) {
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

            // Returned records show the image and status instead of a button.
            loanView.findViewById<View>(R.id.loanReturnImage).visibility =
                View.VISIBLE
            loanView.findViewById<View>(R.id.loanStatusText).visibility =
                View.VISIBLE
            loanView.findViewById<View>(R.id.loanReturnButton).visibility =
                View.GONE

            container.addView(loanView)
        }

        // Read the ID passed from MainActivity after marking an item returned.
        val returnedLoanId = intent.getStringExtra("returned_loan_id")
        val selectedLoan = returnedLoans.find { it.id == returnedLoanId }

        if (savedInstanceState == null && selectedLoan != null) {
            Toast.makeText(
                this,
                "${selectedLoan.item} marked returned",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}