import basis.*;
import java.awt.*;
import java.util.*;

public class GraphSearch extends Fenster implements KnopfLauscher, ListAuswahlLauscher
{   
    private Knopf endButton, resetSetsButton, resetAllButton, iterButton, recButton;
    
    private TextFeld algText, modText;                                         
    private ListAuswahl algList, modList;
    
    private BeschriftungsFeld title1, title2, labelP, labelN, labelWaitTime;   
    private ZahlenFeld zP, zN, zWaitTime;
    
    private AnimLeinwand lw;
    public static Stift pen;
    
    private ButtonSwitch bS1, bS2;
    
    int bS1Index;
    int bS2Index;
    int z1 = 2;
    int z2 = 2;
    String[] bS1Strings = new String[z1];
    String[] bS2Strings = new String[z2];
    
    public  static int     n    = 50;
            static int     edge = 500;
    public  static double  w    = (edge/n);
    public  static double  p    = 0.33;
    
    int     waitTime = 50;
    
    boolean debug    = false;   //true = DebugMode //false = DemoMode
    
    public  static Node[][]  grid       = new Node[n][n];
    private ArrayList <Node> openList   = new ArrayList<>();
    private ArrayList <Node> closedList = new ArrayList<>();
    private ArrayList <Node> path       = new ArrayList<>();
    
    public  static Node start, end, lastTemp;
    
    private Color startCol      = Farbe.rgb(255, 255,   0);
    private Color endCol        = Farbe.rgb(  0, 255,   0);
    private Color wallCol       = Farbe.rgb( 0,    0,   0);
    private Color closedListCol = Farbe.rgb(180,   0, 255);
    private Color openListCol   = Farbe.rgb(  0, 255, 217);
    private Color pathCol       = Farbe.rgb(255,   0,   0);
    
    public GraphSearch()  { initGUI(); initGrid(); draw(start); }

    private void initGUI() 
    {
        this.setzeGroesse(edge+200,edge+250);
        this.setzeTitel("GraphSearchVisual-GUI");
        this.setzeHintergrundFarbe(Farbe.DUNKELGRAU);
        
        title1 = new BeschriftungsFeld("GraphSearch",170,10,400,70);         
            title1.setzeSchriftGroesse(60);        
            title1.setzeSchriftFarbe(Farbe.GRAU);
        title2 = new BeschriftungsFeld("GraphSearch",172,12,400,70);         
            title2.setzeSchriftGroesse(60);        
            title2.setzeSchriftFarbe(Farbe.HELLGRAU);
        labelP = new BeschriftungsFeld("p =",450,647,60,30);                
            labelP.setzeSchriftGroesse(20);        
            labelP.setzeSchriftFarbe(Farbe.WEISS);
        labelN = new BeschriftungsFeld("n =",450,677,60,30);                
            labelN.setzeSchriftGroesse(20);        
            labelN.setzeSchriftFarbe(Farbe.WEISS);
        labelWaitTime = new BeschriftungsFeld("waitTime =",370,707,130,30); 
            labelWaitTime.setzeSchriftGroesse(20); 
            labelWaitTime.setzeSchriftFarbe(Farbe.WEISS);
        
        bS1Strings[0] = "Step: g++";
        bS1Strings[1] = "Step: g+dist";
        bS1 = new ButtonSwitch(z1,bS1Strings,555,685,120,25);   
        bS1.selection(0);
        
        bS2Strings[0] = "end = bottom right";
        bS2Strings[1] = "end = random";
        bS2 = new ButtonSwitch(z2,bS2Strings,555,625,150,25);   
        bS2.selection(0);
        
        endButton       = new Knopf("end",640,10,50,50);                
            endButton.setzeKnopfLauscher(this);
        iterButton      = new Knopf("start iterative",210,660,120,25);  
            iterButton.setzeKnopfLauscher(this);
        recButton       = new Knopf("start recursive",210,685,120,25);  
            recButton.setzeKnopfLauscher(this);
        resetSetsButton = new Knopf("reset sets",330,660,100,25);       
            resetSetsButton.setzeKnopfLauscher(this);
        resetAllButton  = new Knopf("reset all",330,685,100,25);        
            resetAllButton.setzeKnopfLauscher(this);
        
        zP        = new ZahlenFeld(485,650,50,30); 
            zP.setzeZahl(p);
        zN        = new ZahlenFeld(485,680,50,30); 
            zN.setzeZahl(n);
        zWaitTime = new ZahlenFeld(485,710,50,30); 
            zWaitTime.setzeZahl(waitTime);
        
        algText = new TextFeld(3,610,175,30);     
            algText.setzeText("AlgorithmChoise");             
        algList = new ListAuswahl(5,640,170,65);   
            algList.setzeListAuswahlLauscher(this);          
            algList.fuegeAn("A*");
            algList.fuegeAn("GreedyBreadthFirstSearch");
            algList.fuegeAn("UniformCostSearch");
            algList.fuegeAn("BreadthFirstSearch");                  
            algList.fuegeAn("DepthFirstSearch");
        
        modText = new TextFeld(3,540,95,30);
            modText.setzeText("ModeChoise");
        modList = new ListAuswahl(5,570,90,40);  
            modList.setzeListAuswahlLauscher(this);
            modList.fuegeAn("DemoMode"); 
            modList.fuegeAn("DebugMode"); 
        
        lw = new AnimLeinwand(100,100,edge,edge);
        pen = new Stift();  
            pen.maleAuf(lw.stiftEbene(0));
    }
    
    public void initGrid()
    {
        for(int i = 0; i < n; i++) for (int j = 0; j < n; j++) grid[i][j] = new Node(i,j);
        for(Node[] NArr: grid) for (Node N: NArr)  N.addNeighbors();
        start = grid[0][0]; start.wall = false; 
        int endX = 0;
        int endY = 0;
        switch(bS2Index)
        {
            case 0: endX = n-1; endY = n-1; break;
            case 1: endX = (int)(Math.random()*n); endY = (int)(Math.random()*n); break;
        }
        end = grid[endX][endY]; end.wall = false;
        lastTemp = start;
    }
    
    private void reset(boolean resetAll)
    {
        waitTime = zWaitTime.ganzZahl(); 
        for(int i=0; i<bS1.n; i++) if(bS1.choise[i]) bS1Index = i;
        for(int i=0; i<bS2.n; i++) if(bS2.choise[i]) bS2Index = i;
        if(modList.index()==1) debug = true; else debug = false;
        lw.loescheAlles(); openList.clear(); closedList.clear(); path.clear();
        if(resetAll) 
        { 
             n = zN.ganzZahl(); w = (edge/n); p = zP.zahl();
             grid = new Node[n][n]; initGrid();
        }
        openList.add(start); 
        lastTemp = start; draw(start);
    }
    
    private void printResult(boolean solved)
    {
        if(solved) System.out.println("SOLVED! "); else System.out.println("NO SOLUTION! ");
        if(debug) 
        {
            System.out.println("    Visited: "+closedList.size());
            System.out.println("    Steps:   "+(path.size()-1));
            System.out.println("    Cost:    "+path.get(0).g);
        }
        System.out.println();
    }
    
    private void draw(Node temp)
    {
        showPath(lastTemp, true); 
        showWalls(); showSets();  showPath(temp, false);
        pen.setzeFarbe(startCol); start.show(true);
        pen.setzeFarbe(endCol);   end.show(true);
        lastTemp = temp;
        lw.zeigeHG();
    }
    
    private void findPath(Node tempN) 
    {
        path = new ArrayList<>(); path.add(tempN); 
        while(tempN.hasPrevious){ path.add(tempN.previous); tempN = tempN.previous; } 
    }
    
    private void showPath (Node temp, boolean erase)
    {
        if(erase) pen.radiere();
        pen.setzeFarbe(pathCol);
        findPath(temp); pen.setzeLinienBreite((int)w/2); 
        for(int i = 0; i < path.size()-1; i++) showPathPart(path.get(i),path.get(i+1));
        pen.normal(); pen.setzeLinienBreite(1);
    }
    
    private void showPathPart(Node one, Node two) { pen.linie( (one.x*w)+(w/2), (one.y*w)+(w/2), (two.x*w)+(w/2), (two.y*w)+(w/2) ); }
    
    private void showWalls() { pen.setzeFarbe(wallCol); for(Node[] NArr: grid) for(Node N: NArr) N.show(N.wall); }
    
    private void showSets()
    {
        if(debug) 
        { 
            pen.setzeFarbe(closedListCol); for(Node N: closedList) N.show(true);
            pen.setzeFarbe(openListCol);   for(Node N: openList)   N.show(true);
        }
    }
     
    private Node updateNeighbor(Node neighbor, Node temp, double newG, boolean addToOpenSet)
    {
        neighbor.g = newG; 
        neighbor.h = heuristic(neighbor,end); 
        neighbor.f = neighbor.g + neighbor.h;
        neighbor.hasPrevious = true;
        neighbor.previous = temp;
        if(addToOpenSet) openList.add(neighbor);
        return neighbor;
    }
    
    private Node lowestGNode () 
    { 
        int i = 0; 
        for(Node N: openList)  if(N.g < openList.get(i).g) i = openList.indexOf(N); 
        return openList.get(i); 
    }
    
    private Node lowestHNode () 
    { 
        int i = 0; 
        for(Node N: openList)  if(N.h < openList.get(i).h) i = openList.indexOf(N); 
        return openList.get(i); 
    }
    
    private Node lowestFNode () 
    { 
        int i = 0; 
        for(Node N: openList)  if(N.f < openList.get(i).f) i = openList.indexOf(N); 
        return openList.get(i); 
    }
    
    private double heuristic(Node a, Node b) //unitl now: equal to dist
    { 
        double dx = b.x-a.x, dy = b.y-a.y;  
        return Math.sqrt( (dx*dx) + (dy*dy) ); 
    }
    
    private double dist(Node a, Node b) 
    { 
        double dx = b.x-a.x, dy = b.y-a.y;  
        return Math.sqrt( (dx*dx) + (dy*dy) ); 
    }
    
    private Node nextNode(int alg)
    {
        Node next = new Node(-1,-1);
        switch(alg)
        {
            case 0: next = lowestFNode();                   break;
            case 1: next = lowestHNode();                   break;
            case 2: next = lowestGNode();                   break;
            case 3: next = openList.get(0);                 break;
            case 4: next = openList.get(openList.size()-1); break;
        }
        return next;
    }
    
    private void mainAlgorithm_iter(int alg)
    {
        boolean solution = false; Node lastNode = start;
        while (!openList.isEmpty())
        {
            Node temp = nextNode(alg); lastNode = temp; openList.remove(temp); closedList.add(temp);
            if(temp==end) { draw(temp); solution = true; printResult(solution); return; }
            for(Node neighbor: temp.neighbors)
            {
                //newG = end.g+1 so that no g will be updaded if the switch has an error
                double newG = Math.sqrt( (n*n) + (n*n) + 1 );
                switch(bS1Index)
                {
                    case 0: newG = temp.g+1;                      break;
                    case 1: newG = temp.g + dist(temp, neighbor); break;
                }
                if( closedList.contains(neighbor) ||  neighbor.wall )      continue;
                if( openList.contains(neighbor)   && (newG > neighbor.g) ) continue;
                neighbor = updateNeighbor(neighbor, temp, newG, !openList.contains(neighbor));
            }
            draw(temp); wait(waitTime);
        }
        if(!solution){ openList.remove(lastNode); closedList.add(lastNode); draw(lastNode); }
        printResult(solution);
    }
    
    private void mainAlgorithm_rec(int alg, boolean solution)
    {
        Node temp = nextNode(alg); 
        openList.remove(temp); closedList.add(temp);
        if(temp == end) { draw(temp); solution = true; printResult(solution); }
        for(Node neighbor: temp.neighbors)
        {
            //newG = end.g+1 so that no g will be updaded if the switch has an error
            double newG = Math.sqrt( (n*n) + (n*n) )+1;
            switch(bS1Index)
            {
                case 0: newG = temp.g+1;                      break;
                case 1: newG = temp.g + dist(temp, neighbor); break;
            }
            if( closedList.contains(neighbor) ||  neighbor.wall )      continue;
            if( openList.contains(neighbor)   && (newG > neighbor.g) ) continue;
            neighbor = updateNeighbor(neighbor, temp, newG, !openList.contains(neighbor));
        }
        if(!solution) 
        { 
            draw(temp); wait(waitTime); if(openList.isEmpty()){ printResult(solution); return;} 
            mainAlgorithm_rec(alg, solution);
        }
    }
    
    private void wait(int t) { try{ Thread.sleep(t); } catch(InterruptedException e){ e.printStackTrace(); } }

    private void algChoise_iter()
    {
        int alg = algList.index(); draw(start);
        switch(alg) 
        { 
            case 0: mainAlgorithm_iter(alg); break;
            case 1: mainAlgorithm_iter(alg); break; 
            case 2: mainAlgorithm_iter(alg); break; 
            case 3: mainAlgorithm_iter(alg); break; 
            case 4: mainAlgorithm_iter(alg); break;
        }
    }
    
    private void algChoise_rec()
    {
        int alg = algList.index(); draw(start);
        switch(alg) 
        { 
            case 0: mainAlgorithm_rec(alg, false); break;
            case 1: mainAlgorithm_rec(alg, false); break; 
            case 2: mainAlgorithm_rec(alg, false); break; 
            case 3: mainAlgorithm_rec(alg, false); break; 
            case 4: mainAlgorithm_rec(alg, false); break;
        }
    }
    
    @Override
    public void bearbeiteKnopfDruck(Knopf k)
    {
             if(k == endButton)         this.gibFrei();
        else if(k == iterButton)        algChoise_iter();
        else if(k == recButton)         algChoise_rec();
        else if(k == resetSetsButton)   reset(false);
        else if(k == resetAllButton)    reset(true);
    }
    
    @Override
    public void bearbeiteAuswahl(ListAuswahl l) 
    {    
        if(l==modList) modText.setzeText(modList.gewaehlterText());  
        if(l==algList) algText.setzeText(algList.gewaehlterText());
    }
    
    @Override public void bearbeiteDoppelklick(ListAuswahl k){}
}