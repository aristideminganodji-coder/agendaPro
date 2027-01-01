package com.example.agendapro.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendapro.R;
import com.example.agendapro.data.model.Event;
import com.example.agendapro.ui.detail.EventDetailActivity;
import com.example.agendapro.ui.list.EventAdapter;
import com.example.agendapro.ui.list.EventFormBottomSheet;
import com.example.agendapro.ui.viewModel.EventViewModel;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private EventViewModel viewModel;
    private EventAdapter adapter;
    private List<Event> resultList = new ArrayList<>();
    private LiveData<List<Event>> currentLiveData;
    private TextView tvCount, tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        viewModel = new ViewModelProvider(this).get(EventViewModel.class);

        ImageButton btnBack = findViewById(R.id.btnBackSearch);
        EditText editSearch = findViewById(R.id.editSearch);
        TextView tvCancel = findViewById(R.id.tvCancelSearch);
        tvCount = findViewById(R.id.tvSearchResultsCount);
        tvEmpty = findViewById(R.id.tvSearchEmpty);
        RecyclerView recyclerSearch = findViewById(R.id.recyclerSearch);

        recyclerSearch.setLayoutManager(new LinearLayoutManager(this));

        adapter = new EventAdapter(resultList, new EventAdapter.OnEventActionListener() {
            @Override
            public void onEventClick(Event event) {
                EventDetailActivity.start(SearchActivity.this, event);
            }

            @Override
            public void onStartClick(Event event) {
                event.isImportant = !event.isImportant;
                viewModel.update(event);
            }
        });
        recyclerSearch.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        tvCancel.setOnClickListener(v -> finish());

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        editSearch.requestFocus();
    }

    private void performSearch(String query) {
        if (currentLiveData != null) {
            currentLiveData.removeObservers(this);
        }

        currentLiveData = query.isEmpty()
                ? viewModel.getAllEvents()
                : viewModel.searchEvents(query);

        currentLiveData.observe(this, events -> {
            resultList = events != null ? events : new ArrayList<>();
            adapter.setEvents(resultList);
            tvCount.setText(resultList.size() + (resultList.size() <= 1 ? " résultat" : " résultats"));
            tvEmpty.setVisibility(resultList.isEmpty() ? TextView.VISIBLE : TextView.GONE);
        });
    }
}