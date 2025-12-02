package com.zyoolah.salesblitzpro.views;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.services.SBSyncCompletionListener;
import com.zyoolah.salesblitzpro.services.SyncCompletionNotifier;
import com.zyoolah.salesblitzpro.services.SyncService;

public class TopHeaderLayout extends LinearLayout implements SBSyncCompletionListener {

    private ImageView backButton;
    private TextView titleView;
    private TextView subtitleView;
    private ImageView logoView;

    private AlertDialog syncDialog;

    public TopHeaderLayout(Context context) {
        this(context, null);
    }

    public TopHeaderLayout(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TopHeaderLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.top_header, this, true);
        backButton = findViewById(R.id.header_back_button);
        titleView = findViewById(R.id.header_text);
        logoView = findViewById(R.id.header_logo);

        syncDialog = new AlertDialog.Builder(context)
                .setMessage("Please wait whilst we attempt to sync your local records.")
                .setTitle("Syncing in progress")
                .setCancelable(false)
                .create();

        // Decode bitmap with proper scaling to avoid OutOfMemoryError
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 2; // Scale down by factor of 2
        options.inPreferredConfig = Bitmap.Config.RGB_565; // Use less memory
        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.blitz_logo, options);

        if (bitmap != null) {
            Bitmap roundedBitmap = this.getRoundedCroppedBitmap(bitmap);
            logoView.setImageBitmap(roundedBitmap);
            // Recycle the original bitmap to free memory
            bitmap.recycle();
        }

        ((Activity) context).getWindow().setStatusBarColor(((Activity) context).getColor(R.color.offWhite));
    }

    public void configure(boolean showBackButton, String title, String subTitle, boolean showLogo) {
        if (showBackButton) {
            backButton.setVisibility(VISIBLE);
            backButton.setOnClickListener(v -> ((Activity) getContext()).onBackPressed());
        } else {
            backButton.setVisibility(GONE);
        }

        titleView.setText(title);
        if (subTitle != null && !subTitle.isEmpty()) {
            subtitleView = findViewById(R.id.header_subtitle);
            subtitleView.setVisibility(VISIBLE);
            subtitleView.setText(subTitle);
        }
        logoView.setVisibility(showLogo ? VISIBLE : GONE);
    }

    public void configure(boolean showBackButton, String title, String subTitle, boolean showLogo, boolean forSync) {
        this.configure(showBackButton, title, subTitle, showLogo);
        if (forSync) {
            this.registerListener();
            logoView.setOnLongClickListener(v -> {
                syncDialog.show();
                startSync();
                return true;
            });
        }
    }

    private Bitmap getRoundedCroppedBitmap(Bitmap bitmap) {
        if (bitmap == null) {
            return null;
        }

        int widthLight = bitmap.getWidth();
        int heightLight = bitmap.getHeight();

        Bitmap output = Bitmap.createBitmap(widthLight, heightLight, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(output);
        Paint paintColor = new Paint();
        paintColor.setFlags(Paint.ANTI_ALIAS_FLAG);

        RectF rectF = new RectF(new Rect(0, 0, widthLight, heightLight));

        canvas.drawRoundRect(rectF, widthLight / 2, heightLight / 2, paintColor);

        Paint paintImage = new Paint();
        paintImage.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
        canvas.drawBitmap(bitmap, 0, 0, paintImage);

        return output;
    }

    private void startSync() {
        new SyncService(this.getContext()).syncAll();
    }

    @Override
    public void registerListener() {
        new SyncCompletionNotifier().registerListener(this);
    }

    @Override
    public void onSyncCompleted(boolean success) {
        this.syncDialog.dismiss();
        Toast.makeText(this.getContext(),"Sync has finished", Toast.LENGTH_LONG).show();
    }

    public void syncUnsubscribe() {
        new SyncCompletionNotifier().unregisterListener(this);
    }

}
