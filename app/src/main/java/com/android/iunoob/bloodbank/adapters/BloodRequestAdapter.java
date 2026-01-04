package com.android.iunoob.bloodbank.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.iunoob.bloodbank.R;
import com.android.iunoob.bloodbank.viewmodels.CustomUserData;

import java.util.List;

/***
 Project Name: BloodBank
 Project Date: 10/11/18
 Created by: imshakil
 ***/

public class BloodRequestAdapter extends RecyclerView.Adapter<BloodRequestAdapter.PostHolder> {

    private final List<CustomUserData> postLists;

    public static class PostHolder extends RecyclerView.ViewHolder {

        TextView Name, bloodgroup, Address, contact, posted;

        public PostHolder(@NonNull View itemView) {
            super(itemView);

            Name = itemView.findViewById(R.id.reqstUser);
            contact = itemView.findViewById(R.id.targetCN);
            bloodgroup = itemView.findViewById(R.id.targetBG);
            Address = itemView.findViewById(R.id.reqstLocation);
            posted = itemView.findViewById(R.id.posted);
        }
    }

    public BloodRequestAdapter(List<CustomUserData> postLists) {
        this.postLists = postLists;
    }

    @NonNull
    @Override
    public PostHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View listItem = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.request_list_item, parent, false);

        return new PostHolder(listItem);
    }

    @Override
    public void onBindViewHolder(@NonNull PostHolder holder, int position) {

        if (position % 2 == 0) {
            holder.itemView.setBackgroundColor(Color.parseColor("#C13F31"));
        } else {
            holder.itemView.setBackgroundColor(Color.parseColor("#FFFFFF"));
        }

        CustomUserData data = postLists.get(position);

        holder.Name.setText("Posted by: " + data.getName());
        holder.Address.setText("From: " + data.getAddress() + ", " + data.getDivision());
        holder.bloodgroup.setText("Needs " + data.getBloodGroup());
        holder.posted.setText("Posted on: " + data.getTime() + ", " + data.getDate());
        holder.contact.setText(data.getContact());
    }

    @Override
    public int getItemCount() {
        return postLists.size();
    }
}
