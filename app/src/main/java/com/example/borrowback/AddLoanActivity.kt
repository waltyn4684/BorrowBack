package com.example.borrowback

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddLoanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_loan)

        // Keep the form clear of the phone's system bars.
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

        val itemInput = findViewById<EditText>(R.id.itemNameInput)
        val borrowerInput = findViewById<EditText>(R.id.borrowerNameInput)
        val dateText = findViewById<TextView>(R.id.newLoanDateText)
        val loanStore = LoanStore(this)

        // Start a new form empty instead of using the mock-up's sample names.
        // Android can restore typed text when the screen rotates.
        if (savedInstanceState == null) {
            itemInput.text.clear()
            borrowerInput.text.clear()
        }

        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.US)
        dateText.text = "Date Logged: ${dateFormat.format(Date())}"

        findViewById<Button>(R.id.saveLoanButton).setOnClickListener {
            val item = itemInput.text.toString().trim()
            val borrower = borrowerInput.text.toString().trim()

            // Both fields are needed before we can save a useful loan.
            if (item.isEmpty()) {
                itemInput.error = "Enter an item name"
                itemInput.requestFocus()
            } else if (borrower.isEmpty()) {
                borrowerInput.error = "Enter a borrower name"
                borrowerInput.requestFocus()
            } else {
                // Use the actual save date instead of the sample date.
                val date = dateFormat.format(Date())
                loanStore.addLoan(item, borrower, date)

                // Close this form and return to the existing On Loan screen.
                finish()
            }
        }

        findViewById<Button>(R.id.cancelLoanButton).setOnClickListener {
            // Nothing is saved when the user cancels.
            finish()
        }
    }
}