package com.example.assignment1mobileapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import kotlin.math.pow

class MainActivity : AppCompatActivity() {

    // UI refs
    private lateinit var etLoanAmount: EditText
    private lateinit var etAnnualInterest: EditText
    private lateinit var etTenureYears: EditText
    private lateinit var btnCalculateEmi: Button
    private lateinit var tvEmiResult: TextView

    private lateinit var etMonthlyIncome: EditText
    private lateinit var etExpenseDesc: EditText
    private lateinit var etExpenseAmount: EditText
    private lateinit var btnAddExpense: Button
    private lateinit var llExpensesContainer: LinearLayout
    private lateinit var btnComputeBalance: Button
    private lateinit var btnShowSummary: Button
    private lateinit var tvBalanceResult: TextView

    // Data
    private val expenses = ArrayList<Expense>()
    private val nf = NumberFormat.getCurrencyInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // make sure this matches your layout filename

        // Bind views (IDs must match your XML)
        etLoanAmount = findViewById(R.id.etLoanAmount)
        etAnnualInterest = findViewById(R.id.etLoanInterest)
        etTenureYears = findViewById(R.id.etTenureYears)
        btnCalculateEmi = findViewById(R.id.btnCalculateEmi)
        tvEmiResult = findViewById(R.id.tvEmiResult)

        etMonthlyIncome = findViewById(R.id.etMonthlyIncome)
        etExpenseDesc = findViewById(R.id.etExpenseDesc)
        etExpenseAmount = findViewById(R.id.etExpenseAmount)
        btnAddExpense = findViewById(R.id.btnAddExpense)
        llExpensesContainer = findViewById(R.id.llExpensesContainer)
        btnComputeBalance = findViewById(R.id.btnComputeBalance)
        tvBalanceResult = findViewById(R.id.tvBalanceResult)

        // Calculate EMI button
        btnCalculateEmi.setOnClickListener {
            val emi = calculateEmiFromInputs()
            if (emi != null) {
                tvEmiResult.text = "EMI: ${nf.format(emi)} / month"
            }
        }

        // Add expense button
        btnAddExpense.setOnClickListener {
            val desc = etExpenseDesc.text.toString().trim()
            val amtText = etExpenseAmount.text.toString().trim()

            if (desc.isEmpty() || amtText.isEmpty()) {
                Toast.makeText(this, "Provide expense description and amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amt = amtText.toDoubleOrNull()
            if (amt == null || amt < 0) {
                Toast.makeText(this, "Enter valid expense amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            addExpense(desc, amt)
            etExpenseDesc.text.clear()
            etExpenseAmount.text.clear()
        }

        // Compute inline balance button
        btnComputeBalance.setOnClickListener {
            val emi = calculateEmiFromInputs() ?: 0.0
            val income = etMonthlyIncome.text.toString().toDoubleOrNull() ?: 0.0
            val totalExpenses = expenses.sumOf { it.amount }
            val balance = income - (emi + totalExpenses)
            val label = if (balance.compareTo(0.0) >= 0) "Savings" else "Deficit"
            tvBalanceResult.text = "$label: ${nf.format(balance)} (Income ${nf.format(income)} - EMI ${nf.format(emi)} - Expenses ${nf.format(totalExpenses)})"
        }

    }

    // Validate inputs and compute EMI. Returns null if inputs invalid.
    private fun calculateEmiFromInputs(): Double? {
        val p = etLoanAmount.text.toString().toDoubleOrNull()
        val annualRate = etAnnualInterest.text.toString().toDoubleOrNull()
        val tenureYears = etTenureYears.text.toString().toIntOrNull()

        if (p == null || annualRate == null || tenureYears == null) {
            Toast.makeText(this, "Enter valid loan amount, interest and tenure", Toast.LENGTH_SHORT).show()
            return null
        }
        return computeEmi(p, annualRate, tenureYears)
    }

    // EMI formula (handles zero interest)
    private fun computeEmi(P: Double, annualRatePercent: Double, tenureYears: Int): Double {
        val n = tenureYears * 12
        if (n <= 0) return 0.0
        val r = annualRatePercent / 12.0 / 100.0
        return if (r == 0.0) {
            P / n
        } else {
            val factor = (1 + r).pow(n)
            P * r * factor / (factor - 1)
        }
    }

    // Adds an expense to the list and creates a small row in the UI with a Remove button
    private fun addExpense(desc: String, amount: Double) {
        val expense = Expense(desc, amount)
        expenses.add(expense)

        val tv = TextView(this).apply {
            text = "${expense.description}: ${nf.format(expense.amount)}"
            textSize = 14f
            setPadding(6, 6, 6, 6)
        }

        val removeBtn = Button(this).apply {
            text = "Remove"
            textSize = 12f
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(tv, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(removeBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        removeBtn.setOnClickListener {
            // remove from both UI and model
            llExpensesContainer.removeView(row)
            expenses.remove(expense)
        }

        llExpensesContainer.addView(row)
    }
}
