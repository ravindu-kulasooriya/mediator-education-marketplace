package lk.javainstitute.mediator.model;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.BitmapShader;
import android.graphics.Matrix;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation;
import com.bumptech.glide.util.Util;

import java.nio.ByteBuffer;
import java.security.MessageDigest;

public class CircularBorderTransformation extends BitmapTransformation {
    private final int borderSize;
    private final int borderColor;

    public CircularBorderTransformation(int borderSize, int borderColor) {
        this.borderSize = borderSize;
        this.borderColor = borderColor;
    }

    @Override
    protected Bitmap transform(@NonNull BitmapPool pool, @NonNull Bitmap toTransform, int outWidth, int outHeight) {
        int size = Math.min(toTransform.getWidth(), toTransform.getHeight());
        int center = size / 2;

        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        // Crop Image into a Circle
        Paint imagePaint = new Paint();
        imagePaint.setAntiAlias(true);
        BitmapShader shader = new BitmapShader(toTransform, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix matrix = new Matrix();
        matrix.setTranslate(-(toTransform.getWidth() - size) / 2f, -(toTransform.getHeight() - size) / 2f);
        shader.setLocalMatrix(matrix);
        imagePaint.setShader(shader);
        canvas.drawCircle(center, center, center - (borderSize / 2f), imagePaint);

        // Draw the Circular Border
        Paint borderPaint = new Paint();
        borderPaint.setColor(borderColor);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(borderSize);
        borderPaint.setAntiAlias(true);
        canvas.drawCircle(center, center, center - (borderSize / 2f), borderPaint);

        return output;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        return o instanceof CircularBorderTransformation;
    }

    @Override
    public int hashCode() {
        return Util.hashCode(getClass().hashCode(), Util.hashCode(borderSize));
    }

    @Override
    public void updateDiskCacheKey(@NonNull MessageDigest messageDigest) {
        messageDigest.update(ByteBuffer.allocate(4).putInt(borderSize).array());
    }
}
