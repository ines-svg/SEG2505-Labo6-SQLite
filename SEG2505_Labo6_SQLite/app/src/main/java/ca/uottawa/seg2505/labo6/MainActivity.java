package ca.uottawa.seg2505.labo6;

import android.app.Activity;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private MyDBHandler database;
    private EditText nameField, skuField;
    private TextView result;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        database = new MyDBHandler(getApplicationContext());
        nameField = findViewById(R.id.productName);
        skuField = findViewById(R.id.productSKU);
        result = findViewById(R.id.result);
        findViewById(R.id.addButton).setOnClickListener(v -> newProduct());
        findViewById(R.id.findButton).setOnClickListener(v -> lookupProduct());
        findViewById(R.id.deleteButton).setOnClickListener(v -> deleteProduct());
    }

    private String validatedName() {
        String name = nameField.getText().toString().trim();
        if (name.isEmpty()) { result.setText(R.string.required_name); return null; }
        return name;
    }

    public void newProduct() {
        String name = validatedName();
        if (name == null) return;
        final int sku;
        try {
            sku = Integer.parseInt(skuField.getText().toString().trim());
            if (sku < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) { result.setText(R.string.invalid_sku); return; }
        execute(() -> {
            long id = database.addProduct(new Product(0, name, sku));
            return getString(R.string.added, id, name, sku);
        });
    }

    public void lookupProduct() {
        String name = validatedName();
        if (name == null) return;
        execute(() -> {
            Product product = database.findProduct(name);
            return product == null ? getString(R.string.missing, name)
                    : getString(R.string.found, product.getProductID(), product.getName(), product.getSKU());
        });
    }

    public void deleteProduct() {
        String name = validatedName();
        if (name == null) return;
        execute(() -> getString(database.deleteProduct(name) ? R.string.deleted : R.string.missing, name));
    }

    private interface Operation { String run(); }

    private void execute(Operation operation) {
        View focus = getCurrentFocus();
        if (focus != null) ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(focus.getWindowToken(), 0);
        setButtonsEnabled(false);
        worker.execute(() -> {
            String message;
            try { message = operation.run(); }
            catch (SQLiteConstraintException e) { message = getString(R.string.duplicate); }
            catch (SQLiteException e) {
                Log.e("Labo6SQLite", "Échec de l’opération", e);
                message = getString(R.string.db_error);
            }
            final String displayed = message;
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                result.setText(displayed);
                setButtonsEnabled(true);
            });
        });
    }

    private void setButtonsEnabled(boolean enabled) {
        findViewById(R.id.addButton).setEnabled(enabled);
        findViewById(R.id.findButton).setEnabled(enabled);
        findViewById(R.id.deleteButton).setEnabled(enabled);
    }

    @Override protected void onDestroy() {
        // La file unique termine toute opération avant de fermer le helper.
        worker.execute(database::close);
        worker.shutdown();
        super.onDestroy();
    }
}
