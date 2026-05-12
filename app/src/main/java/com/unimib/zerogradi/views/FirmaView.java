package com.unimib.zerogradi.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/**
 * View personalizzata per la firma del cliente
 * Supporta disegno multi-touch con il dito
 */
public class FirmaView extends View {

    private Paint paint;
    private Path currentPath;
    private Bitmap bitmap;
    private Canvas bitmapCanvas;
    private boolean hasFirma = false;

    private static final float TOUCH_TOLERANCE = 4f;
    private float lastX, lastY;

    public FirmaView(Context context) {
        super(context);
        init();
    }

    public FirmaView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public FirmaView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setColor(Color.parseColor("#1565C0")); // Blu professionale
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(4f);

        currentPath = new Path();
        setBackgroundColor(Color.WHITE);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        // Crea bitmap della stessa dimensione della view
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.WHITE);
        bitmapCanvas = new Canvas(bitmap);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // Disegna il bitmap con tutti i tratti precedenti
        if (bitmap != null) {
            canvas.drawBitmap(bitmap, 0, 0, null);
        }
        // Disegna il tratto corrente
        canvas.drawPath(currentPath, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                touchStart(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                touchMove(x, y);
                break;
            case MotionEvent.ACTION_UP:
                touchUp();
                break;
        }
        invalidate();
        return true;
    }

    private void touchStart(float x, float y) {
        currentPath.reset();
        currentPath.moveTo(x, y);
        lastX = x;
        lastY = y;
        hasFirma = true;
    }

    private void touchMove(float x, float y) {
        float dx = Math.abs(x - lastX);
        float dy = Math.abs(y - lastY);

        if (dx >= TOUCH_TOLERANCE || dy >= TOUCH_TOLERANCE) {
            // Usa curva di Bezier per un tratto più fluido
            currentPath.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2);
            lastX = x;
            lastY = y;
        }
    }

    private void touchUp() {
        currentPath.lineTo(lastX, lastY);
        // Salva il tratto nel bitmap
        bitmapCanvas.drawPath(currentPath, paint);
        currentPath.reset();
    }

    /**
     * Cancella la firma
     */
    public void clearFirma() {
        if (bitmap != null) {
            bitmap.eraseColor(Color.WHITE);
        }
        currentPath.reset();
        hasFirma = false;
        invalidate();
    }

    /**
     * Restituisce il bitmap della firma
     */
    public Bitmap getFirmaBitmap() {
        return bitmap;
    }

    /**
     * Controlla se la firma è stata disegnata
     */
    public boolean hasFirma() {
        return hasFirma;
    }

    /**
     * Imposta il colore del tratto
     */
    public void setPenColor(int color) {
        paint.setColor(color);
    }

    /**
     * Imposta lo spessore del tratto
     */
    public void setPenWidth(float width) {
        paint.setStrokeWidth(width);
    }
}