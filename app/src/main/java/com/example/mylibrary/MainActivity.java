package com.example.mylibrary;

import static java.lang.Integer.parseInt;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;


public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    EditText etBook, etAuthor, etPages, etRead;
    TextView tvStatus;
    String loadedTitle = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        etBook = findViewById(R.id.etBook);
        etAuthor = findViewById(R.id.etAuthor);
        etPages = findViewById(R.id.etPages);
        etRead = findViewById(R.id.etRead);
        Button btnSave = findViewById(R.id.btnSave);
        tvStatus = findViewById(R.id.tvStatus);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean good = true;
                String pagesText = etPages.getText().toString();
                String bookText = etBook.getText().toString();
                String authorText = etAuthor.getText().toString();
                String readText = etRead.getText().toString();


                if(bookText.isEmpty()) {
                    etBook.setError("חובה למלא שם הספר");
                    good = false;
                    etBook.requestFocus();
                }

                if(authorText.isEmpty()) {
                    etAuthor.setError("חובה למלא שם הספר");
                    etAuthor.requestFocus();
                    good = false;
                }

                if (pagesText.isEmpty()) {
                    etPages.setError("חובה למלא מספר עמודים");
                    etPages.requestFocus();
                    good = false;
                }

                if (readText.isEmpty()) {
                    etRead.setError("חובה למלא מספר עמודים שנקראו");
                    etRead.requestFocus();
                    good = false;
                }
                int readInt = parseInt(readText);
                int pagesInt = parseInt(pagesText);
                if (readInt < 0 || readInt > pagesInt) {
                    etRead.setError("חובה למלא מספר עמודים בתחום מתאים");
                    etRead.requestFocus();
                    good = false;
                }

                if(!good)
                    return;

                Map<String, Object> book = new HashMap<>();
                book.put("title",bookText);
                book.put("author", authorText);
                book.put("pages", Long.parseLong(pagesText));
                book.put("pagesRead", Long.parseLong(readText));

                tvStatus.setText("שומר...");

                db.collection("books").document("current").set(book)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                tvStatus.setText("נשמר בענן");
                                Toast.makeText(MainActivity.this, "הספר נשמר", Toast.LENGTH_SHORT).show();

                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                tvStatus.setText("השמירה נכשלה: " + e.getMessage());
                            }
                        });
            }
        });

        Button btnLoad = findViewById(R.id.btnLoad);
        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                tvStatus.setText("טוען...");

                db.collection("books").document("current").get()
                        .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot doc) {
                                if (!doc.exists()) {
                                    tvStatus.setText("עוד אין ספר שמור");
                                    return;
                                }

                                etBook.setText(doc.getString("title"));
                                etAuthor.setText(doc.getString("author"));
                                Long pages = doc.getLong("pages");
                                if (pages != null) {
                                    etPages.setText(String.valueOf(pages));
                                } else {
                                    etPages.setText("");
                                }
                                Long read = doc.getLong("pagesRead");
                                if(read != null){
                                    etRead.setText(String.valueOf(read));
                                }
                                else{
                                    etRead.setText("");
                                }

                                double percent = (read*1.0 / pages) * 100;
                                String percentST = String.format("%.2f", percent);
                                String st = "קראת "+ String.valueOf(read) +" עמודים מתוך " + String.valueOf(pages) +"  "+ percentST + "%";
                                tvStatus.setText(st);
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                tvStatus.setText("הטעינה נכשלה: " + e.getMessage());
                            }
                        });

            }
        });

    }
}