package com.nisa.tugasproyek

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter

class ChartFragment : Fragment() {

    private lateinit var pieChart: PieChart

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_chart, container, false)
        pieChart = view.findViewById(R.id.pieChart)
        setupPieChart()
        loadComparisonData()
        return view
    }

    private fun setupPieChart() {
        pieChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            setExtraOffsets(5f, 10f, 5f, 5f)

            // Design Senada Tema Gelap
            isDrawHoleEnabled = true
            setHoleColor(Color.parseColor("#121212"))
            holeRadius = 58f

            // Teks Tengah
            setDrawCenterText(true)
            centerText = "Rasio\nKeuangan"
            setCenterTextColor(Color.WHITE)
            setCenterTextSize(18f)

            // Legend/Keterangan
            legend.isEnabled = true
            legend.textColor = Color.WHITE
            legend.textSize = 12f
            legend.verticalAlignment = com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM
            legend.horizontalAlignment = com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER
        }
    }

    private fun loadComparisonData() {
        val db = AppDatabase.getDatabase(requireContext())
        Thread {
            val transactions = db.transactionDao().getAll()

            // Hitung total masing-masing
            var totalIn = 0f
            var totalOut = 0f

            transactions.forEach {
                if (it.type == "IN") totalIn += it.amount else totalOut += it.amount
            }

            val entries = ArrayList<PieEntry>()

            // Hanya masukkan ke chart jika nilainya lebih dari 0 agar tidak error
            if (totalIn > 0) entries.add(PieEntry(totalIn, "Pemasukan"))
            if (totalOut > 0) entries.add(PieEntry(totalOut, "Pengeluaran"))

            // Warna Senada: Hijau lembut untuk masuk, Merah lembut untuk keluar
            val colors = arrayListOf(
                Color.parseColor("#4CAF50"), // Green
                Color.parseColor("#F44336")  // Red
            )

            activity?.runOnUiThread {
                if (entries.isEmpty()) {
                    pieChart.centerText = "Belum Ada Data"
                    pieChart.invalidate()
                    return@runOnUiThread
                }

                val dataSet = PieDataSet(entries, "")
                dataSet.colors = colors
                dataSet.sliceSpace = 3f
                dataSet.valueTextColor = Color.WHITE
                dataSet.valueTextSize = 14f

                val data = PieData(dataSet)
                data.setValueFormatter(PercentFormatter(pieChart))

                pieChart.data = data
                pieChart.highlightValues(null)
                pieChart.invalidate()
            }
        }.start()
    }
}