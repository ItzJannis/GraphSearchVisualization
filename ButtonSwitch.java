import basis.*;
import java.awt.*;
import java.util.*;

public class ButtonSwitch implements KnopfLauscher
{
    public  Knopf[] buttons;
    private Stift marker;
    
    public String[] strings; 
    public int n, x, y, w, h;
    
    public boolean[] choise;
    
    public ButtonSwitch(int n_, String[] strings_, int x_, int y_, int w_, int h_)
    {
        n = n_; x = x_;  y = y_; w = w_; h = h_;
        strings = new String[n];
        buttons = new Knopf[n];
        choise = new boolean[n];
        for(int i=0; i<n; i++)
        {
            choise[i]  = false;
            strings[i] = strings_[i];
            buttons[i] = new Knopf(strings[i],x,y+(30*i),w,h);
            buttons[i].setzeKnopfLauscher(this);
        }
        marker = new Stift(); 
            marker.setzeSchriftGroesse(20);
    }
    
    public void selection(int index)
    {
        int[] xPos = new int[n];
        int[] yPos = new int[n];
        for(int i=0; i<n; i++)
        {
            xPos[i] = (int)(buttons[i].hPosition()-10);
            yPos[i] = (int)(buttons[i].vPosition()+20);
        }
        for(int i=0; i<n; i++)
        {
            if(i==index)
            {
                marker.radiere(); selectionDraw(xPos[i], yPos[i], 'O');
                marker.normal(); selectionDraw(xPos[i], yPos[i], 'X');
                choise[i] = true;
            }
            else
            {
                marker.radiere(); selectionDraw(xPos[i], yPos[i], 'X');
                marker.normal(); selectionDraw(xPos[i], yPos[i], 'O');
                choise[i] = false; 
            }
        }
    }
    
    private void selectionDraw(int xPos, int yPos, char c)
    {
        marker.hoch();
        marker.bewegeAuf(xPos, yPos);
        marker.runter();
        if(c == 'X') marker.setzeFarbe(Farbe.GRUEN);
        if(c == 'O') marker.setzeFarbe(Farbe.ROT);
        marker.schreibe(c);
    }
    
    @Override
    public void bearbeiteKnopfDruck(Knopf k) { for(int i=0; i<n; i++) if(k == buttons[i]) selection(i); }
}
