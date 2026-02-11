package app.netlify.dev4rju9.questionsbarrage;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;
import java.util.HashSet;
import java.util.Set;

import app.netlify.dev4rju9.questionsbarrage.databinding.ActivityMainBinding;
import app.netlify.dev4rju9.questionsbarrage.databinding.SingleLayoutBinding;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    private Set<String> names;
    private Adapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initData(true);

        binding.recyler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new Adapter(this);
        binding.recyler.setAdapter(adapter);

        binding.buttonAdd.setOnClickListener( v -> {
            String text = binding.editText.getText().toString().trim();
            binding.editText.setText("");
            names.add(text);
            sharedPreferences.edit().putInt(text, 0).apply();
            adapter.notifyDataSetChanged();
            initData(false);
        });

    }

    private void initData (boolean fetch) {

        sharedPreferences = this.getSharedPreferences("App", Context.MODE_PRIVATE);

        String NAMES = "names";
        if (fetch) {
            names = sharedPreferences.getStringSet(NAMES, new HashSet<>());
        } else {
            if (names == null || names.isEmpty()) return;
            sharedPreferences.edit()
                    .putStringSet(NAMES, names)
                    .apply();
        }

    }

    class Adapter extends RecyclerView.Adapter<Adapter.Holder> {

        private Context context;

        public Adapter(Context context) {
            this.context = context;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(SingleLayoutBinding
                    .inflate(LayoutInflater.from(context), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {

            String[] n = names.toArray(new String[0]);

            holder.title.setText(n[position]);
            String countText = "" + sharedPreferences.getInt(n[position], 0);
            holder.count.setText(countText);

            holder.container_title.setOnLongClickListener( v -> {

                String[] mNames = names.toArray(new String[0]);
                HashSet<String> nameList;
                nameList = new HashSet<>();

                int size = names.size();
                for (int i=0; i<size; i++) {
                    if (i != position) {
                        nameList.add(mNames[i]);
                    } else {
                        sharedPreferences.edit().remove(mNames[i]).apply();
                    }
                }

                names = new HashSet<>(nameList);
                notifyDataSetChanged();

                return true;
            });

            holder.container_title.setOnClickListener( v -> {
                String[] mNames = names.toArray(new String[0]);
                int count = sharedPreferences.getInt(mNames[position], 0);
                count++;
                sharedPreferences.edit().putInt(mNames[position], count).apply();
                notifyDataSetChanged();
            });

            holder.container_count.setOnClickListener( v -> {
                String[] mNames = names.toArray(new String[0]);
                int count = sharedPreferences.getInt(mNames[position], 0);
                count++;
                sharedPreferences.edit().putInt(mNames[position], count).apply();
                notifyDataSetChanged();
            });

            holder.container_count.setOnLongClickListener( v -> {
                String[] mNames = names.toArray(new String[0]);
                int count = sharedPreferences.getInt(mNames[position], 0);
                count--;
                sharedPreferences.edit().putInt(mNames[position], count).apply();
                notifyDataSetChanged();
                return true;
            });

        }

        @Override
        public int getItemCount() {
            return names.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            TextView title, count;
            ViewGroup container_title, container_count;

            public Holder(SingleLayoutBinding binding) {
                super(binding.getRoot());
                title = binding.title;
                count = binding.count;
                container_title = binding.containerTitle;
                container_count = binding.containerCount;
            }
        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        initData(false);
    }
}