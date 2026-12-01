package com.daycounter.app

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: AppPreferences
    private lateinit var tvDaysCount: TextView
    private lateinit var tvStartDate: TextView
    private lateinit var tvGoalStatus: TextView
    private lateinit var btnReset: Button
    private lateinit var btnSetGoal: Button
    private lateinit var rvHistory: RecyclerView
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = AppPreferences(this)

        tvDaysCount = findViewById(R.id.tvDaysCount)
        tvStartDate = findViewById(R.id.tvStartDate)
        tvGoalStatus = findViewById(R.id.tvGoalStatus)
        btnReset = findViewById(R.id.btnReset)
        btnSetGoal = findViewById(R.id.btnSetGoal)
        rvHistory = findViewById(R.id.rvHistory)

        historyAdapter = HistoryAdapter(mutableListOf())
        rvHistory.layoutManager = LinearLayoutManager(this)
        rvHistory.adapter = historyAdapter

        btnReset.setOnClickListener { showResetDialog() }
        btnSetGoal.setOnClickListener { showGoalDialog() }

        updateUI()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val days = prefs.getDaysElapsed()
        val goal = prefs.getGoal()
        val startDate = prefs.getStartDate()
        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())

        tvDaysCount.text = "$days روز"
        tvStartDate.text = "شروع: ${sdf.format(Date(startDate))}"

        if (goal > 0) {
            if (days >= goal) {
                tvGoalStatus.text = "🎉 هدف $goal روزه رو پاس کردی!"
                tvGoalStatus.setTextColor(getColor(R.color.green))
            } else {
                val remaining = goal - days
                tvGoalStatus.text = "هدف: $goal روز | $remaining روز مونده"
                tvGoalStatus.setTextColor(getColor(R.color.red))
            }
        } else {
            tvGoalStatus.text = "هدفی تعیین نشده"
            tvGoalStatus.setTextColor(getColor(R.color.gray))
        }

        val history = prefs.getHistory()
        historyAdapter.updateData(history)

        updateWidget()
    }

    private fun showResetDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_reset, null)
        val etStartNumber = dialogView.findViewById<EditText>(R.id.etStartNumber)
        etStartNumber.setText("0")

        AlertDialog.Builder(this)
            .setTitle("ریست کردن")
            .setMessage("از چه عددی شروع کنیم؟")
            .setView(dialogView)
            .setPositiveButton("ریست") { _, _ ->
                val startNum = etStartNumber.text.toString().toIntOrNull() ?: 0
                val goal = prefs.getGoal()
                val days = prefs.getDaysElapsed()

                // Save to history before reset
                prefs.addToHistory(
                    days = days,
                    goalReached = goal > 0 && days >= goal,
                    goal = goal
                )

                prefs.reset(startNum)
                updateUI()
                Toast.makeText(this, "ریست شد!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("لغو", null)
            .show()
    }

    private fun showGoalDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_goal, null)
        val etGoal = dialogView.findViewById<EditText>(R.id.etGoal)
        etGoal.setText(prefs.getGoal().toString())

        AlertDialog.Builder(this)
            .setTitle("تعیین هدف")
            .setView(dialogView)
            .setPositiveButton("ذخیره") { _, _ ->
                val goal = etGoal.text.toString().toIntOrNull() ?: 0
                prefs.setGoal(goal)
                updateUI()
                Toast.makeText(this, "هدف $goal روزه ذخیره شد", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("لغو", null)
            .show()
    }

    private fun updateWidget() {
        val intent = Intent(this, DayCounterWidget::class.java)
        intent.action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        val ids = AppWidgetManager.getInstance(application)
            .getAppWidgetIds(ComponentName(application, DayCounterWidget::class.java))
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        sendBroadcast(intent)
    }
}
