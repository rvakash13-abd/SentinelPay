package com.example.devhoursapp

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.devhoursapp.databinding.TransactionRowBinding

class TransactionAdapter(
    private var transactions: List<TransactionModel>
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: TransactionRowBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = TransactionRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = transactions.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val transaction = transactions[position]

        holder.binding.txtUser.text =
            "User: ${transaction.userId} | ₹${transaction.amount}"

        holder.binding.txtLocation.text =
            "${transaction.location} | Risk: ${transaction.riskScore}"

        holder.binding.txtStatus.text = transaction.status

        when (transaction.status) {
            "APPROVED" ->
                holder.binding.txtStatus.setTextColor(Color.GREEN)
            "STEP-UP AUTH" ->
                holder.binding.txtStatus.setTextColor(Color.parseColor("#FFA000"))
            "BLOCKED" ->
                holder.binding.txtStatus.setTextColor(Color.RED)
        }

        holder.itemView.setOnClickListener {
            val context: Context = holder.itemView.context
            val intent = Intent(context, TransactionDetailActivity::class.java)

            intent.putExtra("userId", transaction.userId)
            intent.putExtra("amount", transaction.amount)
            intent.putExtra("location", transaction.location)
            intent.putExtra("deviceId", transaction.deviceId)
            intent.putExtra("timestamp", transaction.timestamp)
            intent.putExtra("riskScore", transaction.riskScore)
            intent.putExtra("status", transaction.status)
            intent.putExtra("riskReason", transaction.riskReason)   // ✅ FIXED


            context.startActivity(intent)
        }
    }

    fun updateList(newList: List<TransactionModel>) {
        transactions = newList
        notifyDataSetChanged()
    }
}