import basis.*;
import java.awt.*;
import java.util.*;

public class Node
{
    double f = 0, g = 0, h = 0;  int x , y;
    boolean wall = false;   
    boolean hasPrevious = false;    Node previous;
    ArrayList <Node> neighbors = new ArrayList<>();
    
    Node(int x_, int y_) { x = x_; y = y_; double q = Math.random(); if(q < GraphSearch.p) wall = true; }
    
    public void addNeighbors()
    {
        if( (x > 0)               && (y > 0) )                neighbors.add(GraphSearch.grid[x-1][y-1]);//top left
        if                           (y > 0)                  neighbors.add(GraphSearch.grid[x  ][y-1]);//top
        if( (x < GraphSearch.n-1) && (y > 0) )                neighbors.add(GraphSearch.grid[x+1][y-1]);//top right
        if  (x < GraphSearch.n-1)                             neighbors.add(GraphSearch.grid[x+1][y  ]);//right
        if( (x < GraphSearch.n-1) && (y < GraphSearch.n-1) )  neighbors.add(GraphSearch.grid[x+1][y+1]);//bottom right
        if                           (y < GraphSearch.n-1)    neighbors.add(GraphSearch.grid[x  ][y+1]);//botttom
        if( (x > 0)               && (y < GraphSearch.n-1) )  neighbors.add(GraphSearch.grid[x-1][y+1]);//bottom left
        if  (x > 0)                                           neighbors.add(GraphSearch.grid[x-1][y  ]);//left
    }
    
    public void show(boolean fill)
    {
        double w = GraphSearch.w;
        double circleX = (x*w)+(w/2);
        double circleY = (y*w)+(w/2);
        GraphSearch.pen.kreis(circleX, circleY, w/3);
        if(fill) GraphSearch.pen.fuelle(GraphSearch.pen.farbe(), GraphSearch.pen.farbe());
    }
}