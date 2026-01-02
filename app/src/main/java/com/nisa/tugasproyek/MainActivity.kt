package com.nisa.tugasproyek

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private var selectedDate: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.getDatabase(this)
        val navView: BottomNavigationView = findViewById(R.id.bottom_navigation)
        val fab: FloatingActionButton = findViewById(R.id.fabAdd)

        // Memuat halaman utama saat aplikasi dibuka
        loadFragment(HomeFragment())

        navView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> loadFragment(HomeFragment())
                R.id.nav_chart -> loadFragment(ChartFragment())
            }
            true
        }

        fab.setOnClickListener { showAddDialog() }
    }

    private fun loadFragment(f: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, f)
            .commit()
    }

    private fun showAddDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add, null)
        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etAmount = view.findViewById<EditText>(R.id.etAmount)
        val cbIncome = view.findViewById<CheckBox>(R.id.cbIncome)
        val btnDate = view.findViewById<Button>(R.id.btnDate)
        val tvDate = view.findViewById<TextView>(R.id.tvDate)

        btnDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                val picked = Calendar.getInstance()
                picked.set(y, m, d)
                selectedDate = picked.timeInMillis
                tvDate.text = "$d/${m + 1}/$y"
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        AlertDialog.Builder(this)
            .setTitle("Tambah Transaksi")
            .setView(view)
            .setPositiveButton("SIMPAN") { _, _ ->
                val title = etTitle.text.toString()
                val amount = etAmount.text.toString().toIntOrNull() ?: 0
                val type = if (cbIncome.isChecked) "IN" else "OUT"

                if (title.isNotEmpty() && amount > 0) {
                    val trx = Transaction(title = title, amount = amount, type = type, category = "Umum", date = selectedDate)
                    Thread {
                        db.transactionDao().insert(trx)
                        runOnUiThread { loadFragment(HomeFragment()) }
                    }.start()
                }
            }
            .setNegativeButton("BATAL", null)
            .show()
    }
}