package com.android.iunoob.bloodbank.fragments;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.iunoob.bloodbank.R;
import com.android.iunoob.bloodbank.adapters.SearchDonorAdapter;
import com.android.iunoob.bloodbank.viewmodels.DonorData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SearchDonorFragment extends Fragment {

    private View view;

    private FirebaseAuth mAuth;
    private DatabaseReference db_ref;

    private Spinner bloodgroup, division;
    private Button btnsearch;
    private ProgressDialog pd;

    private List<DonorData> donorItem;
    private RecyclerView recyclerView;
    private SearchDonorAdapter sdadapter;

    public SearchDonorFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        view = inflater.inflate(R.layout.search_donor_fragment, container, false);

        pd = new ProgressDialog(getActivity());
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);

        mAuth = FirebaseAuth.getInstance();
        db_ref = FirebaseDatabase.getInstance().getReference("donors");

        bloodgroup = view.findViewById(R.id.btngetBloodGroup);
        division = view.findViewById(R.id.btngetDivison);
        btnsearch = view.findViewById(R.id.btnSearch);
        recyclerView = view.findViewById(R.id.showDonorList);

        if (getActivity() != null) {
            getActivity().setTitle("Find Blood Donor");
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.addItemDecoration(
                new DividerItemDecoration(getContext(), LinearLayoutManager.VERTICAL)
        );

        donorItem = new ArrayList<>();
        sdadapter = new SearchDonorAdapter(donorItem);
        recyclerView.setAdapter(sdadapter);

        btnsearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                pd.show();
                donorItem.clear();
                sdadapter.notifyDataSetChanged();

                Query query = db_ref
                        .child(division.getSelectedItem().toString())
                        .child(bloodgroup.getSelectedItem().toString());

                query.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                        if (dataSnapshot.exists()) {
                            for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                DonorData donorData = snapshot.getValue(DonorData.class);
                                if (donorData != null) {
                                    donorItem.add(donorData);
                                }
                            }
                            sdadapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(
                                    getActivity(),
                                    "No donors found!",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                        pd.dismiss();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.e("SearchDonor", databaseError.getMessage());
                        pd.dismiss();
                    }
                });
            }
        });

        return view;
    }
}
