package com.ptithcm.movieproject.helpers;

import android.view.View;

public class OnSwipeTouchListener implements View.OnTouchListener {
    private final android.view.GestureDetector gestureDetector;

    public OnSwipeTouchListener(android.content.Context ctx) {
        gestureDetector = new android.view.GestureDetector(ctx, new GestureListener());
    }

    @Override
    public boolean onTouch(View v, android.view.MotionEvent event) {
        return gestureDetector.onTouchEvent(event);
    }

    private final class GestureListener extends android.view.GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 50;
        private static final int SWIPE_VELOCITY_THRESHOLD = 50;

        @Override
        public boolean onDown(android.view.MotionEvent e) {
            return true;
        }

        @Override
        public boolean onFling(android.view.MotionEvent e1, android.view.MotionEvent e2, float velocityX, float velocityY) {
            boolean result = false;
            try {
                float diffY = e2.getY() - e1.getY();
                float diffX = e2.getX() - e1.getX();
                if (Math.abs(diffX) > Math.abs(diffY)) {
                    if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                        if (diffX > 0) {
                            onSwipeRight();
                        } else {
                            onSwipeLeft();
                        }
                        result = true;
                    }
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            return result;
        }
    }

    public void onSwipeRight() {}
    public void onSwipeLeft() {}
}
