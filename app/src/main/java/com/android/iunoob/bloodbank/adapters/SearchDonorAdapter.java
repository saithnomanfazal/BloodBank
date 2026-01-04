package com.android.iunoob.bloodbank.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.iunoob.bloodbank.R;
import com.android.iunoob.bloodbank.viewmodels.DonorData;

import java.util.List;

/***
 Project Name: BloodBank
 Project Date: 10/11/18
 Created by: imshakil
 ***/

public class SearchDonorAdapter extends RecyclerView.Adapter<SearchDonorAdapter.PostHolder> {

    private final List<DonorData> postLists;

    public static class PostHolder extends RecyclerView.ViewHolder {

        TextView Name, Address, contact, posted, totaldonate;

        public PostHolder(@NonNull View itemView) {
            super(itemView);

            Name = itemView.findViewById(R.id.donorName);
            contact = itemView.findViewById(R.id.donorContact);
            totaldonate = itemView.findViewById(R.id.totaldonate);
            Address = itemView.findViewById(R.id.donorAddress);
            posted = itemView.findViewById(R.id.lastdonate);
        }
    }

    public SearchDonorAdapter(List<DonorData> postLists) {
        this.postLists = postLists;
    }

    @NonNull
    @Override
    public PostHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View listItem = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.search_donor_item, parent, false);

        return new PostHolder(listItem);
    }

    @Override
    public void onBindViewHolder(@NonNull PostHolder holder, int position) {

        if (position % 2 == 0) {
            holder.itemView.setBackgroundColor(Color.parseColor("#C13F31"));
        } else {
            holder.itemView.setBackgroundColor(Color.parseColor("#FFFFFF"));
        }

        DonorData donorData = postLists.get(position);

        holder.Name.setText("Name: " + donorData.getName());
        holder.contact.setText(donorData.getContact());
        holder.Address.setText("Address: " + donorData.getAddress());
        holder.totaldonate.setText("Total Donation: " + donorData.getTotalDonate() + " times");
        holder.posted.setText("Last Donation: " + donorData.getLastDonate());
    }

    @Override
    public int getItemCount() {
        return postLists.size();
    }
}
