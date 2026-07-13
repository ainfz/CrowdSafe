package com.example.crowdsafe;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyReportsActivity extends AppCompatActivity
        implements OnReportActionListener {

    RecyclerView recyclerView;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        recyclerView = findViewById(R.id.recyclerReports);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        sessionManager = new SessionManager(this);

        loadReports();
    }

    private void loadReports() {

        HazardApi api = RetrofitClient.getClient().create(HazardApi.class);

        api.getMyReports(sessionManager.getUserName())
                .enqueue(new Callback<ApiResponse>() {

                    @Override
                    public void onResponse(Call<ApiResponse> call,
                                           Response<ApiResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isSuccess()) {

                            ReportAdapter adapter =
                                    new ReportAdapter(
                                            MyReportsActivity.this,
                                            response.body().getHazards(),
                                            MyReportsActivity.this
                                    );

                            recyclerView.setAdapter(adapter);

                        }

                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {

                        Toast.makeText(
                                MyReportsActivity.this,
                                t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                    }
                });

    }

    // =============================
    // DELETE REPORT
    // =============================

    @Override
    public void onDelete(Hazard hazard) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Report")
                .setMessage("Are you sure?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    HazardApi api =
                            RetrofitClient.getClient().create(HazardApi.class);

                    api.deleteHazard(new Hazard(hazard.getId()))
                            .enqueue(new Callback<ApiResponse>() {

                                @Override
                                public void onResponse(
                                        Call<ApiResponse> call,
                                        Response<ApiResponse> response) {

                                    Toast.makeText(
                                            MyReportsActivity.this,
                                            "Deleted successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    loadReports();

                                }

                                @Override
                                public void onFailure(
                                        Call<ApiResponse> call,
                                        Throwable t) {

                                    Toast.makeText(
                                            MyReportsActivity.this,
                                            t.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();

                                }

                            });

                })
                .setNegativeButton("Cancel", null)
                .show();

    }

    // =============================
    // EDIT REPORT
    // =============================

    @Override
    public void onEdit(Hazard hazard) {

        EditText edit = new EditText(this);

        edit.setText(hazard.getDescription());

        new AlertDialog.Builder(this)
                .setTitle("Edit Report")
                .setView(edit)
                .setPositiveButton("Save", (dialog, which) -> {

                    hazard.setDescription(
                            edit.getText().toString()
                    );

                    HazardApi api =
                            RetrofitClient.getClient().create(HazardApi.class);

                    api.updateHazard(hazard)
                            .enqueue(new Callback<ApiResponse>() {

                                @Override
                                public void onResponse(
                                        Call<ApiResponse> call,
                                        Response<ApiResponse> response) {

                                    Toast.makeText(
                                            MyReportsActivity.this,
                                            "Updated successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    loadReports();

                                }

                                @Override
                                public void onFailure(
                                        Call<ApiResponse> call,
                                        Throwable t) {

                                    Toast.makeText(
                                            MyReportsActivity.this,
                                            t.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();

                                }

                            });

                })
                .setNegativeButton("Cancel", null)
                .show();

    }

}