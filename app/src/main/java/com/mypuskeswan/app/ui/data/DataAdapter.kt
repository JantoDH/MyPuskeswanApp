package com.mypuskeswan.app.ui.data

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mypuskeswan.app.data.dto.PelayananRecord
import com.mypuskeswan.app.databinding.ItemDataBinding

class DataAdapter : ListAdapter<PelayananRecord, DataAdapter.DataViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<PelayananRecord>() {
            override fun areItemsTheSame(oldItem: PelayananRecord, newItem: PelayananRecord) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: PelayananRecord, newItem: PelayananRecord) =
                oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataViewHolder {
        val binding = ItemDataBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DataViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DataViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DataViewHolder(private val binding: ItemDataBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(record: PelayananRecord) {
            binding.tvTanggal.text = record.tanggal
            binding.tvSpesies.text = record.spesies
            binding.tvDiagnosis.text = record.diagnosis
            binding.tvLokasi.text = "${record.desa}, ${record.kecamatan}"
            binding.tvPemilik.text = record.namaPemilik
            binding.tvSakit.text = "${record.jmlHewanSakit} sakit / ${record.jmlPopulasi} populasi"

            // Color code by diagnosis
            val color = if (record.diagnosis.contains("Vitamin", ignoreCase = true)) {
                0xFF16a34a.toInt() // green
            } else {
                0xFFea580c.toInt() // orange
            }
            binding.tvDiagnosis.setTextColor(color)
        }
    }
}
