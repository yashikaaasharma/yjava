package com.yashika.neongrid.shared;

/**
 * Represents the state of a single player for network transmission.
 * Author: Yashika Sharma
 */
public class PlayerState {
    public int id;
    public float x;
    public float y;
    public byte direction; // 1=UP, 2=DOWN, 3=LEFT, 4=RIGHT
    public boolean alive;
    public boolean boosting;
    
    public int lastIx = -1;
    public int lastIy = -1;
    
    public static final int MAX_TRAIL_LENGTH = 1500; // ~7.5 seconds of trail length
    public int[] histX = new int[MAX_TRAIL_LENGTH];
    public int[] histY = new int[MAX_TRAIL_LENGTH];
    public int histHead = 0;
    public int histCount = 0;
    
    public void addHistory(int ix, int iy) {
        histX[histHead] = ix;
        histY[histHead] = iy;
        histHead = (histHead + 1) % MAX_TRAIL_LENGTH;
        if (histCount < MAX_TRAIL_LENGTH) histCount++;
    }
    
    public PlayerState(int id) {
        this.id = id;
        this.alive = true;
    }
}
