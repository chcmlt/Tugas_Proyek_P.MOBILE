package com.nisa.tugasproyek

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadData(view)
    }

    private fun loadData(rootView: View) {
        val recyclerView = rootView.findViewById<RecyclerView>(R.id.recyclerView)
        val tvBalance = rootView.findViewById<TextView>(R.id.tvTotalBalance)
        val tvIncome = rootView.findViewById<TextView>(R.id.tvTotalIncome)
        val db = AppDatabase.getDatabase(requireContext())

        Thread {
            val transactions = db.transactionDao().getAll()

            // Hitung Saldo
            var totalIn = 0
            var totalOut = 0
            transactions.forEach {
                if (it.type == "IN") totalIn += it.amount else totalOut += it.amount
            }
            val sisaSaldo = totalIn - totalOut

            // PROSES PENGELOMPOKKAN TANGGAL
            val groupedList = mutableListOf<Any>()
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            var lastDate = ""

            transactions.forEach { trx ->
                val dateStr = sdf.format(Date(trx.date))
                if (dateStr != lastDate) {
                    groupedList.add(dateStr) // Tambah Header Tanggal
                    lastDate = dateStr
                }
                groupedList.add(trx) // Tambah Item Transaksi
            }

            activity?.runOnUiThread {
                tvBalance?.text = "Rp ${String.format("%,d", sisaSaldo)}"
                tvIncome?.text = "Total Pemasukan: Rp ${String.format("%,d", totalIn)}"

                recyclerView?.layoutManager = LinearLayoutManager(context)
                recyclerView?.adapter = TransactionAdapter(groupedList,
                    onItemClick = { /* edit logic */ },
                    onItemLongClick = { showDeleteConfirm(it) }
                )
            }
        }.start()
    }

    private fun showDeleteConfirm(trx: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Transaksi")
            .setMessage("Hapus '${trx.title}'?")
            .setPositiveButton("YA") { _, _ ->
                Thread {
                    AppDatabase.getDatabase(requireContext()).transactionDao().delete(trx)
                    activity?.runOnUiThread { view?.let { loadData(it) } }
                }.start()
            }
            .setNegativeButton("TIDAK", null).show()
    }
}