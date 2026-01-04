package com.android.iunoob.bloodbank.fragments;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.iunoob.bloodbank.R;
import com.android.iunoob.bloodbank.activities.Dashboard;
import com.android.iunoob.bloodbank.viewmodels.DonorData;
import com.android.iunoob.bloodbank.viewmodels.UserData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.TimeZone;

/***
 Project Name: BloodBank
 Project Date: 10/12/18
 ***/

public class AchievmentsView extends Fragment {

    private ProgressDialog pd;
    private DatabaseReference db_ref, user_ref;
    private FirebaseAuth mAuth;

    private TextView totalDonate, lastDonate, nextDonate, donateInfo;
    private LinearLayout yesno;
    private Button yes;

    private String[] bloodgroup, divisionlist;
    private String lastDate = "";

    private int day, month, year, totday;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        View view = inflater.inflate(R.layout.user_achievment_fragment, container, false);

        if (getActivity() != null) {
            getActivity().setTitle("Achievements");
        }

        pd = new ProgressDialog(getActivity());
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);

        bloodgroup = getResources().getStringArray(R.array.Blood_Group);
        divisionlist = getResources().getStringArray(R.array.division_list);

        totalDonate = view.findViewById(R.id.settotalDonate);
        lastDonate = view.findViewById(R.id.setLastDonate);
        donateInfo = view.findViewById(R.id.donateInfo);
        nextDonate = view.findViewById(R.id.nextDonate);
        yesno = view.findViewById(R.id.yesnolayout);
        yes = view.findViewById(R.id.btnYes);

        mAuth = FirebaseAuth.getInstance();
        db_ref = FirebaseDatabase.getInstance().getReference("donors");
        user_ref = FirebaseDatabase.getInstance().getReference("users");

        if (mAuth.getCurrentUser() == null) {
            return view;
        }

        pd.show();
        Query userQ = user_ref.child(mAuth.getCurrentUser().getUid());

        userQ.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!snapshot.exists()) {
                    pd.dismiss();
                    Toast.makeText(getActivity(), "User not found", Toast.LENGTH_LONG).show();
                    return;
                }

                UserData user = snapshot.getValue(UserData.class);
                if (user == null) {
                    pd.dismiss();
                    return;
                }

                int div = user.getDivision();
                int bg = user.getBloodGroup();

                Query donorQ = db_ref.child(divisionlist[div])
                        .child(bloodgroup[bg])
                        .child(mAuth.getCurrentUser().getUid());

                donorQ.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot donorSnap) {
                        pd.dismiss();

                        if (!donorSnap.exists()) {
                            view.findViewById(R.id.donorAchiev).setVisibility(View.GONE);
                            view.findViewById(R.id.ShowInof).setVisibility(View.VISIBLE);
                            Toast.makeText(getActivity(),
                                    "Update your profile to be a donor first.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        DonorData donor = donorSnap.getValue(DonorData.class);
                        if (donor == null) return;

                        totalDonate.setText(donor.getTotalDonate() + " times");

                        if (donor.getTotalDonate() == 0) {
                            lastDate = "01/01/2001";
                            lastDonate.setText("Do not donate yet!");
                        } else {
                            lastDate = donor.getLastDonate();
                            lastDonate.setText(lastDate);
                        }

                        calculateNextDonation(donor, div, bg);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("ACHIEVE", error.getMessage());
                        pd.dismiss();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("USER", error.getMessage());
                pd.dismiss();
            }
        });

        return view;
    }

    private void calculateNextDonation(DonorData donor, int div, int bg) {

        String[] parts = lastDate.split("/");
        if (parts.length != 3) return;

        day = Integer.parseInt(parts[0]);
        month = Integer.parseInt(parts[1]);
        year = Integer.parseInt(parts[2]);

        Calendar cal = Calendar.getInstance(TimeZone.getDefault());
        int curDay = cal.get(Calendar.DAY_OF_MONTH);
        int curMonth = cal.get(Calendar.MONTH) + 1;
        int curYear = cal.get(Calendar.YEAR);

        totday = (curYear - year) * 365 + (curMonth - month) * 30 + (curDay - day);

        if (totday > 120) {
            donateInfo.setText("Have you donated today?");
            nextDonate.setVisibility(View.GONE);
            yesno.setVisibility(View.VISIBLE);

            yes.setOnClickListener(v -> {
                db_ref.child(divisionlist[div])
                        .child(bloodgroup[bg])
                        .child(mAuth.getCurrentUser().getUid())
                        .child("LastDonate")
                        .setValue(curDay + "/" + curMonth + "/" + curYear);

                db_ref.child(divisionlist[div])
                        .child(bloodgroup[bg])
                        .child(mAuth.getCurrentUser().getUid())
                        .child("TotalDonate")
                        .setValue(donor.getTotalDonate() + 1);

                startActivity(new Intent(getActivity(), Dashboard.class));
            });

        } else {
            donateInfo.setText("Next donation available in:");
            yesno.setVisibility(View.GONE);
            nextDonate.setVisibility(View.VISIBLE);
            nextDonate.setText((120 - totday) + " days");
        }
    }
}
