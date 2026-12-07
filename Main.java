import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Network Connectivity & Shortest Path Optimization System
 * Individual OEL Project | Saifullah Ashique | 25CSE27
 * Java Swing | Core graph algorithms and data structures implemented manually.
 */
public class Main extends JFrame {
    static final Color BG=new Color(12,18,31), SIDE=new Color(17,27,44), PANEL=new Color(23,35,55), PANEL2=new Color(29,44,67),
            BORDER=new Color(48,66,91), TEXT=new Color(231,239,250), MUTED=new Color(145,164,188), CYAN=new Color(42,190,210), BLUE=new Color(65,125,235), GREEN=new Color(55,190,135), RED=new Color(235,93,105), AMBER=new Color(245,178,75);
    static final String DATA_FILE="data/network.csv";
    Graph graph=new Graph();
    DefaultTableModel nodeModel,edgeModel,perfModel;
    JTable nodeTable,edgeTable,perfTable;
    JLabel nodeCount,edgeCount,statusLabel,routeSummary,pageTitle;
    JTextArea output;
    GraphCanvas canvas;
    JComboBox<String> sourceBox,destBox,startBox,failEdgeBox;
    JTextField nodeName,edgeFrom,edgeTo,edgeWeight;
    JPanel content;
    CardLayout cards; JPanel cardPanel;
    String activePage="Dashboard";

    public Main(){
        super("NEXUS | Network Connectivity & Shortest Path Optimization");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setMinimumSize(new Dimension(1120,720)); setSize(1420,880); setLocationRelativeTo(null);
        setIconImage(new java.awt.image.BufferedImage(1,1,java.awt.image.BufferedImage.TYPE_INT_ARGB));
        loadData(); buildUI(); refreshAll();
    }
    static void installTheme(){
        try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}
        UIManager.put("OptionPane.background",PANEL); UIManager.put("Panel.background",PANEL);
        UIManager.put("OptionPane.messageForeground",TEXT); UIManager.put("Button.background",PANEL2); UIManager.put("Button.foreground",TEXT);
    }
    void buildUI(){
        JPanel root=new JPanel(new BorderLayout()); root.setBackground(BG);
        root.add(buildSidebar(),BorderLayout.WEST);
        JPanel main=new JPanel(new BorderLayout()); main.setBackground(BG);
        main.add(buildTopbar(),BorderLayout.NORTH);
        cards=new CardLayout(); cardPanel=new JPanel(cards); cardPanel.setBackground(BG);
        cardPanel.add(dashboardPage(),"Dashboard"); cardPanel.add(graphPage(),"Graph Manager"); cardPanel.add(algorithmsPage(),"Algorithms");
        cardPanel.add(failurePage(),"Failure Simulation"); cardPanel.add(performancePage(),"Performance Lab"); cardPanel.add(aboutPage(),"About");
        main.add(cardPanel,BorderLayout.CENTER); root.add(main,BorderLayout.CENTER); setContentPane(root);
    }
    JPanel buildSidebar(){
        JPanel p=new JPanel(); p.setPreferredSize(new Dimension(235,10)); p.setBackground(SIDE); p.setBorder(new MatteBorder(0,0,0,1,BORDER)); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        JLabel brand=new JLabel("  NEXUS"); brand.setForeground(TEXT); brand.setFont(new Font("Segoe UI",Font.BOLD,25)); brand.setBorder(new EmptyBorder(27,18,4,10)); p.add(brand);
        JLabel sub=new JLabel("     NETWORK INTELLIGENCE"); sub.setForeground(CYAN); sub.setFont(new Font("Segoe UI",Font.BOLD,9)); sub.setBorder(new EmptyBorder(0,18,30,5)); p.add(sub);
        String[][] nav={{"OVERVIEW","Dashboard"},{"NETWORK","Graph Manager"},{"ANALYSIS","Algorithms"},{"RESILIENCE","Failure Simulation"},{"BENCHMARKS","Performance Lab"},{"INFO","About"}};
        for(String[] n:nav){ JLabel section=new JLabel(n[0]); section.setForeground(MUTED); section.setFont(new Font("Segoe UI",Font.BOLD,9)); section.setBorder(new EmptyBorder(12,22,7,5)); p.add(section); JButton b=navButton(n[1]); b.addActionListener(e->navigate(n[1])); p.add(b); }
        p.add(Box.createVerticalGlue()); JLabel footer=new JLabel("  INDIVIDUAL OEL  •  25CSE27  "); footer.setForeground(MUTED); footer.setFont(new Font("Segoe UI",Font.PLAIN,9)); footer.setBorder(new EmptyBorder(15,8,20,5)); p.add(footer); return p;
    }
    void applyButtonStyle(JButton b, Color background, Color foreground) {
        // Use BasicButtonUI so Windows native Look & Feel cannot replace our dark colors with white defaults.
        b.setUI(new BasicButtonUI());
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setForeground(foreground);
        b.setBackground(background);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setRolloverEnabled(false);
    }
    JButton navButton(String name){
        JButton b=new JButton("   "+name);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(225,43));
        b.setPreferredSize(new Dimension(225,43));
        applyButtonStyle(b,SIDE,TEXT);
        b.setBorder(new EmptyBorder(10,14,10,5));
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){b.setBackground(PANEL2);}
            public void mouseExited(MouseEvent e){b.setBackground(SIDE);}
        });
        return b;
    }
    String iconFor(String s){switch(s){case "Dashboard":return "▦";case "Graph Manager":return "⌘";case "Algorithms":return "⇄";case "Failure Simulation":return "⚡";case "Performance Lab":return "▥";default:return "ⓘ";}}
    JPanel buildTopbar(){JPanel p=new JPanel(new BorderLayout());p.setBackground(BG);p.setBorder(new EmptyBorder(20,28,16,28));pageTitle=new JLabel("NETWORK OPERATIONS  /  "+activePage.toUpperCase());pageTitle.setForeground(MUTED);pageTitle.setFont(new Font("Segoe UI",Font.BOLD,11));JLabel user=new JLabel("●  SAIFULLAH ASHIQUE     |     25CSE27  ");user.setForeground(CYAN);user.setFont(new Font("Segoe UI",Font.BOLD,11));p.add(pageTitle,BorderLayout.WEST);p.add(user,BorderLayout.EAST);return p;}
    void navigate(String page){activePage=page;cards.show(cardPanel,page);if(pageTitle!=null)pageTitle.setText("NETWORK OPERATIONS  /  "+page.toUpperCase());refreshAll();}
    JPanel pageBase(){JPanel p=new JPanel(new BorderLayout(0,16));p.setBackground(BG);p.setBorder(new EmptyBorder(5,28,25,28));return p;}
    JPanel heading(String title,String desc){JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));JLabel t=new JLabel(title);t.setForeground(TEXT);t.setFont(new Font("Segoe UI",Font.BOLD,25));JLabel d=new JLabel(desc);d.setForeground(MUTED);d.setFont(new Font("Segoe UI",Font.PLAIN,12));p.add(t);p.add(Box.createVerticalStrut(5));p.add(d);return p;}
    JPanel card(String title){JPanel p=new JPanel(new BorderLayout(8,10));p.setBackground(PANEL);p.setBorder(new CompoundBorder(new LineBorder(BORDER,1,true),new EmptyBorder(16,17,16,17)));if(title!=null){JLabel l=new JLabel(title);l.setForeground(TEXT);l.setFont(new Font("Segoe UI",Font.BOLD,14));p.add(l,BorderLayout.NORTH);}return p;}
    JLabel label(String s){JLabel l=new JLabel(s);l.setForeground(MUTED);l.setFont(new Font("Segoe UI",Font.BOLD,10));return l;}
    JLabel metric(String value,String name,Color accent){JLabel l=new JLabel("<html><div style='font-size:25px;font-weight:bold;color:#"+hex(accent)+"'>"+value+"</div><div style='font-size:11px;color:#91A4BC'>"+name+"</div></html>");return l;}
    String hex(Color c){return String.format("%02x%02x%02x",c.getRed(),c.getGreen(),c.getBlue());}
    JButton button(String text,Color color){
        JButton b=new JButton(text);
        applyButtonStyle(b,color,Color.WHITE);
        b.setFont(new Font("Segoe UI",Font.BOLD,11));
        b.setBorder(new EmptyBorder(10,14,10,14));
        return b;
    }
    JTextField field(String hint){JTextField f=new JTextField();f.setToolTipText(hint);f.setForeground(TEXT);f.setCaretColor(CYAN);f.setBackground(PANEL2);f.setFont(new Font("Segoe UI",Font.PLAIN,12));f.setBorder(new CompoundBorder(new LineBorder(BORDER,1,true),new EmptyBorder(9,10,9,10)));f.setPreferredSize(new Dimension(150,36));return f;}
    JComboBox<String> combo(){
        JComboBox<String> c=new JComboBox<>();
        c.setUI(new BasicComboBoxUI(){
            @Override protected JButton createArrowButton(){
                JButton arrow=new BasicArrowButton(SwingConstants.SOUTH,PANEL2,BORDER,TEXT,BORDER);
                arrow.setBackground(PANEL2);
                arrow.setForeground(TEXT);
                arrow.setOpaque(true);
                arrow.setFocusPainted(false);
                arrow.setBorder(new MatteBorder(0,1,0,0,BORDER));
                return arrow;
            }
        });
        c.setEditable(true);
        c.setEditor(new BasicComboBoxEditor(){
            @Override protected JTextField createEditorComponent(){
                JTextField field=new JTextField();
                field.setEditable(false);
                field.setFocusable(false);
                field.setOpaque(true);
                field.setBackground(PANEL2);
                field.setForeground(TEXT);
                field.setCaretColor(TEXT);
                field.setSelectionColor(new Color(45,88,130));
                field.setSelectedTextColor(Color.WHITE);
                field.setFont(new Font("Segoe UI",Font.PLAIN,12));
                field.setBorder(new EmptyBorder(5,8,5,8));
                return field;
            }
        });
        c.setOpaque(true);
        c.setBackground(PANEL2);
        c.setForeground(TEXT);
        c.setFont(new Font("Segoe UI",Font.PLAIN,12));
        c.setBorder(new LineBorder(BORDER,1,true));
        c.setMaximumRowCount(12);
        c.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                JLabel item=(JLabel)super.getListCellRendererComponent(list,value,index,selected,focus);
                item.setOpaque(true);
                item.setFont(new Font("Segoe UI",Font.PLAIN,12));
                item.setForeground(selected?Color.WHITE:TEXT);
                item.setBackground(selected?new Color(45,88,130):PANEL2);
                item.setBorder(new EmptyBorder(6,8,6,8));
                return item;
            }
        });
        c.setPreferredSize(new Dimension(250,38));
        return c;
    }
    JScrollPane scroll(Component c){JScrollPane s=new JScrollPane(c);s.getViewport().setBackground(PANEL);s.setBorder(new LineBorder(BORDER,1));return s;}
    JTable table(DefaultTableModel m){JTable t=new JTable(m);t.setBackground(PANEL);t.setForeground(TEXT);t.setGridColor(BORDER);t.setRowHeight(29);t.setFont(new Font("Segoe UI",Font.PLAIN,12));t.getTableHeader().setBackground(PANEL2);t.getTableHeader().setForeground(CYAN);t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,11));t.setSelectionBackground(new Color(45,88,130));t.setSelectionForeground(Color.WHITE);return t;}

    JPanel dashboardPage(){JPanel p=pageBase();p.add(heading("Network Overview","Monitor your weighted graph, connectivity and route optimization."),BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(15,15));body.setOpaque(false);JPanel metrics=new JPanel(new GridLayout(1,4,12,0));metrics.setOpaque(false);nodeCount=metric("0","TOTAL NODES",CYAN);edgeCount=metric("0","ACTIVE CONNECTIONS",BLUE);statusLabel=metric("ONLINE","NETWORK STATUS",GREEN);routeSummary=metric("Ready","ROUTE ENGINE",AMBER);
        for(JLabel l:new JLabel[]{nodeCount,edgeCount,statusLabel,routeSummary}){JPanel c=card(null);c.add(l,BorderLayout.CENTER);metrics.add(c);}body.add(metrics,BorderLayout.NORTH);
        JPanel center=new JPanel(new GridLayout(1,2,15,0));center.setOpaque(false);JPanel graphCard=card("LIVE NETWORK TOPOLOGY");canvas=new GraphCanvas();graphCard.add(canvas,BorderLayout.CENTER);JPanel quick=card("QUICK ACTIONS");quick.setLayout(new GridLayout(5,1,8,8));JButton a=button("Manage Network",BLUE),b=button("Run Algorithms",CYAN),c=button("Simulate Link Failure",RED),d=button("Performance Analysis",GREEN),e=button("Save Network",PANEL2);a.addActionListener(x->navigate("Graph Manager"));b.addActionListener(x->navigate("Algorithms"));c.addActionListener(x->navigate("Failure Simulation"));d.addActionListener(x->navigate("Performance Lab"));e.addActionListener(x->saveData());for(JButton z:new JButton[]{a,b,c,d,e})quick.add(z);center.add(graphCard);center.add(quick);body.add(center,BorderLayout.CENTER);p.add(body,BorderLayout.CENTER);return p;}

    JPanel graphPage(){JPanel p=pageBase();p.add(heading("Graph Manager","Create nodes and weighted connections. Changes are reflected in the live topology."),BorderLayout.NORTH);JPanel body=new JPanel(new GridLayout(1,2,14,0));body.setOpaque(false);
        JPanel left=card("NODE MANAGEMENT");JPanel nf=new JPanel(new GridLayout(2,2,8,7));nf.setOpaque(false);nodeName=field("City / node name");JButton add=button("Add Node",BLUE),remove=button("Remove Selected Node",RED);nf.add(label("NODE NAME"));nf.add(new JLabel());nf.add(nodeName);nf.add(add);left.add(nf,BorderLayout.NORTH);nodeModel=new DefaultTableModel(new String[]{"Node ID","Node Name","Degree"},0){public boolean isCellEditable(int r,int c){return false;}};nodeTable=table(nodeModel);left.add(scroll(nodeTable),BorderLayout.CENTER);remove.addActionListener(e->removeSelectedNode());left.add(remove,BorderLayout.SOUTH);add.addActionListener(e->addNode());
        JPanel right=card("CONNECTION MANAGEMENT");JPanel ef=new JPanel(new GridLayout(4,2,8,7));ef.setOpaque(false);edgeFrom=field("From node");edgeTo=field("To node");edgeWeight=field("Distance / cost");JButton addEdge=button("Add Connection",CYAN);ef.add(label("FROM NODE"));ef.add(label("TO NODE"));ef.add(edgeFrom);ef.add(edgeTo);ef.add(label("WEIGHT (NON-NEGATIVE)"));ef.add(new JLabel());ef.add(edgeWeight);ef.add(addEdge);right.add(ef,BorderLayout.NORTH);edgeModel=new DefaultTableModel(new String[]{"From","To","Weight","Status"},0){public boolean isCellEditable(int r,int c){return false;}};edgeTable=table(edgeModel);right.add(scroll(edgeTable),BorderLayout.CENTER);JButton rem=button("Remove Selected Connection",RED);rem.addActionListener(e->removeSelectedEdge());addEdge.addActionListener(e->addEdge());right.add(rem,BorderLayout.SOUTH);body.add(left);body.add(right);p.add(body,BorderLayout.CENTER);return p;}

    JPanel algorithmsPage(){JPanel p=pageBase();p.add(heading("Graph Algorithms","Execute traversal, shortest-path and connectivity operations."),BorderLayout.NORTH);JPanel body=new JPanel(new BorderLayout(12,12));body.setOpaque(false);JPanel controls=card("ALGORITHM CONTROLS");JPanel row=new JPanel(new FlowLayout(FlowLayout.LEFT,10,4));row.setOpaque(false);startBox=combo();sourceBox=combo();destBox=combo();row.add(label("START / SOURCE"));row.add(startBox);row.add(label("DESTINATION"));row.add(destBox);controls.add(row,BorderLayout.NORTH);JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,8,5));actions.setOpaque(false);JButton bfs=button("Run BFS",BLUE),dfs=button("Run DFS",CYAN),dij=button("Dijkstra Shortest Path",GREEN),conn=button("Check Connectivity",AMBER);actions.add(bfs);actions.add(dfs);actions.add(dij);actions.add(conn);controls.add(actions,BorderLayout.CENTER);output=new JTextArea();output.setEditable(false);output.setLineWrap(true);output.setWrapStyleWord(true);output.setBackground(new Color(9,15,26));output.setForeground(new Color(178,220,235));output.setFont(new Font(Font.MONOSPACED,Font.PLAIN,13));output.setBorder(new EmptyBorder(14,14,14,14));JPanel result=card("EXECUTION OUTPUT");result.add(scroll(output),BorderLayout.CENTER);body.add(controls,BorderLayout.NORTH);body.add(result,BorderLayout.CENTER);p.add(body,BorderLayout.CENTER);
        bfs.addActionListener(e->runTraversal(true));dfs.addActionListener(e->runTraversal(false));dij.addActionListener(e->runDijkstra());conn.addActionListener(e->checkConnectivity());return p;}

    JPanel failurePage(){JPanel p=pageBase();p.add(heading("Resilience & Failure Simulation","Temporarily disable a connection, inspect an alternative route, then restore it. Simulation failures reset when the application restarts."),BorderLayout.NORTH);JPanel body=new JPanel(new GridLayout(1,2,14,0));body.setOpaque(false);JPanel left=card("LINK FAILURE CONTROL");failEdgeBox=combo();JPanel selector=new JPanel();selector.setOpaque(false);selector.setLayout(new BoxLayout(selector,BoxLayout.Y_AXIS));JLabel selectorLabel=label("SELECT CONNECTION TO SIMULATE OR RESTORE");selectorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);failEdgeBox.setAlignmentX(Component.LEFT_ALIGNMENT);failEdgeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));selector.add(selectorLabel);selector.add(Box.createVerticalStrut(9));selector.add(failEdgeBox);left.add(selector,BorderLayout.NORTH);left.add(Box.createVerticalGlue(),BorderLayout.CENTER);JPanel actions=new JPanel(new GridLayout(3,1,8,8));actions.setOpaque(false);JButton fail=button("Simulate Failure & Find Alternative",RED),restore=button("Restore Selected Connection",GREEN),all=button("Check Overall Connectivity",BLUE);actions.add(fail);actions.add(restore);actions.add(all);left.add(actions,BorderLayout.SOUTH);JPanel right=card("SIMULATION REPORT");JTextArea report=new JTextArea("Select a connection and simulate a failure.\nThe system will disable the edge, check reachability and calculate an alternative shortest route if one exists.");report.setEditable(false);report.setForeground(TEXT);report.setBackground(new Color(9,15,26));report.setFont(new Font(Font.MONOSPACED,Font.PLAIN,13));report.setLineWrap(true);report.setWrapStyleWord(true);report.setBorder(new EmptyBorder(14,14,14,14));right.add(scroll(report),BorderLayout.CENTER);body.add(left);body.add(right);p.add(body,BorderLayout.CENTER);
        fail.addActionListener(e->{String key=(String)failEdgeBox.getSelectedItem();if(key==null)return;Edge edge=graph.edgeFromKey(key.replace(" [FAILED]",""));if(edge==null||!edge.active)return;edge.active=false;StringBuilder s=new StringBuilder("FAILURE SIMULATION\n===================\nDisabled link: "+edge.from+" <-> "+edge.to+"\nWeight: "+edge.weight+"\n\n");boolean connected=graph.isConnected();s.append("Network fully connected: ").append(connected?"YES":"NO").append("\n");PathResult r=graph.dijkstra(edge.from,edge.to);if(r.found)s.append("Alternative path between affected endpoints: ").append(String.join(" -> ",r.path)).append("\nAlternative cost: ").append(fmt(r.distance)).append("\n");else s.append("No alternative path exists between the failed link endpoints.\n");report.setText(s.toString());refreshAll();});
        restore.addActionListener(e->{String key=(String)failEdgeBox.getSelectedItem();Edge edge=key==null?null:graph.edgeFromKey(key.replace(" [FAILED]",""));if(edge!=null){edge.active=true;report.setText("Connection restored: "+edge.from+" <-> "+edge.to+"\nNetwork data refreshed.");refreshAll();}});
        all.addActionListener(e->report.setText("NETWORK CONNECTIVITY\n=====================\nNodes: "+graph.nodes.size()+"\nActive edges: "+graph.activeEdgeCount()+"\nConnected: "+(graph.isConnected()?"YES":"NO")+"\nConnected components: "+graph.components().size()));return p;}

    JPanel performancePage(){JPanel p=pageBase();p.add(heading("Performance Lab","Measure actual execution time on generated graphs. Results are measured on this computer."),BorderLayout.NORTH);JPanel body=new JPanel(new BorderLayout(12,12));body.setOpaque(false);JPanel top=card("BENCHMARK CONTROLS");JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));controls.setOpaque(false);JButton run=button("Run Benchmark Suite",GREEN),clear=button("Clear Results",PANEL2);controls.add(run);controls.add(clear);top.add(controls,BorderLayout.CENTER);perfModel=new DefaultTableModel(new String[]{"Nodes","Edges","Representation","Algorithm","Time (ms)"},0){public boolean isCellEditable(int r,int c){return false;}};perfTable=table(perfModel);JPanel results=card("MEASURED RESULTS");results.add(scroll(perfTable),BorderLayout.CENTER);JTextArea note=new JTextArea("Method: benchmark uses generated sparse and dense weighted graphs. Each algorithm is warmed up and timed with System.nanoTime. Results vary by hardware and JVM; do not treat them as universal constants.");note.setEditable(false);note.setLineWrap(true);note.setWrapStyleWord(true);note.setBackground(PANEL2);note.setForeground(MUTED);note.setBorder(new EmptyBorder(10,12,10,12));body.add(top,BorderLayout.NORTH);body.add(results,BorderLayout.CENTER);body.add(note,BorderLayout.SOUTH);p.add(body,BorderLayout.CENTER);run.addActionListener(e->runBenchmarks());clear.addActionListener(e->perfModel.setRowCount(0));return p;}

    JPanel aboutPage(){JPanel p=pageBase();p.add(heading("Project Information","Open Ended Lab | Department of Computer Systems Engineering"),BorderLayout.NORTH);JPanel c=card("PROJECT PROFILE");JTextArea t=new JTextArea("NETWORK CONNECTIVITY & SHORTEST PATH OPTIMIZATION SYSTEM\n\nStudent: Saifullah Ashique\nRoll No: 25CSE27\nBatch: 25CSE\nProgram: B.E. Computer Systems Engineering\nUniversity: Quaid-e-Awam University of Engineering, Science & Technology (QUEST), Nawabshah\nCourse Activity: Open Ended Lab (OEL)\nInstructor: Professor Dr. Irfana Memon\nLanguage: Java | GUI: Java Swing\n\nCORE TOPICS\n• Graph representation: Adjacency List and Adjacency Matrix\n• Breadth-First Search (BFS) and Depth-First Search (DFS)\n• Dijkstra shortest path using a manually implemented Min-Heap\n• Connectivity analysis and connection failure simulation\n• Performance comparison and complexity analysis\n\nAcademic simulation: city names and distances are sample data, not live navigation information.");t.setEditable(false);t.setForeground(TEXT);t.setBackground(PANEL);t.setFont(new Font("Segoe UI",Font.PLAIN,14));t.setBorder(new EmptyBorder(15,15,15,15));c.add(scroll(t),BorderLayout.CENTER);p.add(c,BorderLayout.CENTER);return p;}

    void addNode(){String name=nodeName.getText().trim();if(name.isEmpty()){msg("Enter a node name.");return;}if(!graph.addNode(name)){msg("Node already exists. Use a unique name.");return;}nodeName.setText("");refreshAll();}
    void removeSelectedNode(){int r=nodeTable.getSelectedRow();if(r<0){msg("Select a node first.");return;}String id=(String)nodeModel.getValueAt(r,0);graph.removeNode(id);refreshAll();}
    void addEdge(){String a=edgeFrom.getText().trim(),b=edgeTo.getText().trim();try{double w=Double.parseDouble(edgeWeight.getText().trim());if(w<0||!Double.isFinite(w))throw new NumberFormatException();if(!graph.addEdge(a,b,w)){msg("Check that both nodes exist and are different. A connection may already exist.");return;}edgeFrom.setText("");edgeTo.setText("");edgeWeight.setText("");refreshAll();}catch(NumberFormatException ex){msg("Enter a valid non-negative numeric weight.");}}
    void removeSelectedEdge(){int r=edgeTable.getSelectedRow();if(r<0){msg("Select a connection first.");return;}graph.removeEdge((String)edgeModel.getValueAt(r,0),(String)edgeModel.getValueAt(r,1));refreshAll();}
    void runTraversal(boolean bfs){String start=(String)startBox.getSelectedItem();if(start==null){msg("Add at least one node first.");return;}long t=System.nanoTime();java.util.List<String> order=bfs?graph.bfs(start):graph.dfs(start);double ms=(System.nanoTime()-t)/1e6;output.setText((bfs?"BREADTH-FIRST SEARCH (BFS)":"DEPTH-FIRST SEARCH (DFS)")+"\n================================\nStart node: "+start+"\nTraversal order: "+String.join(" → ",order)+"\nVisited nodes: "+order.size()+" / "+graph.nodes.size()+"\nExecution time: "+fmt(ms)+" ms\n\nNote: traversal follows active connections only.");}
    void runDijkstra(){String s=(String)sourceBox.getSelectedItem(),d=(String)destBox.getSelectedItem();if(s==null||d==null){msg("Add at least two nodes first.");return;}long t=System.nanoTime();PathResult r=graph.dijkstra(s,d);double ms=(System.nanoTime()-t)/1e6;if(!r.found)output.setText("NO ROUTE FOUND\n\nNo active path exists from "+s+" to "+d+".");else output.setText("DIJKSTRA SHORTEST PATH\n======================\nSource: "+s+"\nDestination: "+d+"\nOptimal route: "+String.join(" → ",r.path)+"\nTotal weight: "+fmt(r.distance)+"\nHops: "+(r.path.size()-1)+"\nExecution time: "+fmt(ms)+" ms\n\nAlgorithm: Dijkstra with a custom binary min-heap.");canvas.highlight=new HashSet<>(r.path);canvas.repaint();}
    void checkConnectivity(){java.util.List<java.util.List<String>> comps=graph.components();StringBuilder b=new StringBuilder("CONNECTIVITY ANALYSIS\n=====================\nNetwork fully connected: ").append(comps.size()<=1?"YES":"NO").append("\nConnected components: ").append(comps.size()).append("\n\n");for(int i=0;i<comps.size();i++)b.append("Component ").append(i+1).append(": ").append(String.join(", ",comps.get(i))).append("\n");output.setText(b.toString());}
    void runBenchmarks(){perfModel.setRowCount(0);int[] sizes={50,100,250,500};for(int n:sizes){Graph sparse=Graph.generated(n,false),dense=Graph.generated(Math.min(n,180),true);benchmarkOne(sparse,"Sparse / Adjacency List");benchmarkOne(dense,"Dense / Adjacency List");}msg("Benchmark completed. Actual measurements have been added to the table.");}
    void benchmarkOne(Graph g,String kind){String s=g.nodes.keySet().iterator().next(),d=null;for(String x:g.nodes.keySet())d=x;MatrixGraph m=new MatrixGraph(g);for(int i=0;i<2;i++){g.bfs(s);g.dfs(s);g.dijkstra(s,d);m.bfs(s);m.dfs(s);m.dijkstra(s,d);}long t=System.nanoTime();g.bfs(s);double bfs=(System.nanoTime()-t)/1e6;t=System.nanoTime();g.dfs(s);double dfs=(System.nanoTime()-t)/1e6;t=System.nanoTime();g.dijkstra(s,d);double dij=(System.nanoTime()-t)/1e6;perfModel.addRow(new Object[]{g.nodes.size(),g.activeEdgeCount(),kind,"BFS (List)",fmt(bfs)});perfModel.addRow(new Object[]{g.nodes.size(),g.activeEdgeCount(),kind,"DFS (List)",fmt(dfs)});perfModel.addRow(new Object[]{g.nodes.size(),g.activeEdgeCount(),kind,"Dijkstra (Heap)",fmt(dij)});t=System.nanoTime();m.bfs(s);bfs=(System.nanoTime()-t)/1e6;t=System.nanoTime();m.dfs(s);dfs=(System.nanoTime()-t)/1e6;t=System.nanoTime();m.dijkstra(s,d);dij=(System.nanoTime()-t)/1e6;perfModel.addRow(new Object[]{g.nodes.size(),g.activeEdgeCount(),kind,"BFS (Matrix)",fmt(bfs)});perfModel.addRow(new Object[]{g.nodes.size(),g.activeEdgeCount(),kind,"DFS (Matrix)",fmt(dfs)});perfModel.addRow(new Object[]{g.nodes.size(),g.activeEdgeCount(),kind,"Dijkstra (Matrix)",fmt(dij)});}
    void refreshAll(){if(nodeModel!=null){nodeModel.setRowCount(0);for(Node n:graph.nodes.values())nodeModel.addRow(new Object[]{n.id,n.id,graph.degree(n.id)});}if(edgeModel!=null){edgeModel.setRowCount(0);for(Edge e:graph.edges)edgeModel.addRow(new Object[]{e.from,e.to,fmt(e.weight),e.active?"ACTIVE":"FAILED"});}refreshCombo(startBox);refreshCombo(sourceBox);refreshCombo(destBox);refreshFailureCombo();if(nodeCount!=null)nodeCount.setText("<html><div style='font-size:25px;font-weight:bold;color:#"+hex(CYAN)+"'>"+graph.nodes.size()+"</div><div style='font-size:11px;color:#91A4BC'>TOTAL NODES</div></html>");if(edgeCount!=null)edgeCount.setText("<html><div style='font-size:25px;font-weight:bold;color:#"+hex(BLUE)+"'>"+graph.activeEdgeCount()+"</div><div style='font-size:11px;color:#91A4BC'>ACTIVE CONNECTIONS</div></html>");if(statusLabel!=null)statusLabel.setText("<html><div style='font-size:25px;font-weight:bold;color:#"+hex(graph.isConnected()?GREEN:AMBER)+"'>"+(graph.isConnected()?"CONNECTED":"PARTITIONED")+"</div><div style='font-size:11px;color:#91A4BC'>NETWORK STATUS</div></html>");if(routeSummary!=null)routeSummary.setText("<html><div style='font-size:25px;font-weight:bold;color:#"+hex(AMBER)+"'>READY</div><div style='font-size:11px;color:#91A4BC'>ROUTE ENGINE</div></html>");if(canvas!=null)canvas.repaint();}
    void refreshCombo(JComboBox<String> c){if(c==null)return;String old=(String)c.getSelectedItem();c.removeAllItems();for(String s:graph.nodes.keySet())c.addItem(s);if(old!=null) c.setSelectedItem(old);}
    void refreshFailureCombo(){if(failEdgeBox==null)return;String old=(String)failEdgeBox.getSelectedItem();failEdgeBox.removeAllItems();for(Edge e:graph.edges)failEdgeBox.addItem(e.key()+(e.active?"":" [FAILED]"));if(old!=null)failEdgeBox.setSelectedItem(old);}
    void msg(String s){
        JButton ok=button("OK",BLUE);
        JOptionPane pane=new JOptionPane(s,JOptionPane.INFORMATION_MESSAGE,JOptionPane.DEFAULT_OPTION,null,new Object[]{ok},ok);
        JDialog dialog=pane.createDialog(this,"NEXUS");
        ok.addActionListener(e->dialog.dispose());
        dialog.setVisible(true);
    }
    static String fmt(double d){return String.format(Locale.US,"%.3f",d);}
    void saveData(){
        try{
            Path p=Paths.get(DATA_FILE);
            Files.createDirectories(p.getParent());
            try(BufferedWriter w=Files.newBufferedWriter(p,StandardCharsets.UTF_8)){
                w.write("TYPE,FROM,TO,WEIGHT,ACTIVE\n");
                for(String n:graph.nodes.keySet()) w.write("NODE,\""+csv(n)+"\",,,\n");
                // Failure simulation is temporary; persist the network topology as operational.
                for(Edge e:graph.edges) w.write("EDGE,\""+csv(e.from)+"\",\""+csv(e.to)+"\","+e.weight+",true\n");
            }
            msg("Network topology saved successfully. Temporary simulated failures will reset on next launch.");
        }catch(Exception ex){msg("Could not save data: "+ex.getMessage());}
    }
    String csv(String s){return s.replace("\"","\"\"");}
    void loadData(){Path p=Paths.get(DATA_FILE);if(!Files.exists(p)){seed();return;}try(BufferedReader r=Files.newBufferedReader(p,StandardCharsets.UTF_8)){String line;r.readLine();while((line=r.readLine())!=null){String[] a=parseCsv(line);if(a.length<2)continue;if(a[0].equals("NODE"))graph.addNode(a[1]);else if(a[0].equals("EDGE")&&a.length>=5){graph.addEdge(a[1],a[2],Double.parseDouble(a[3]));Edge e=graph.edge(a[1],a[2]);if(e!=null)e.active=true;}}}catch(Exception ex){graph=new Graph();seed();}}
    String[] parseCsv(String line){java.util.List<String> out=new ArrayList<>();StringBuilder b=new StringBuilder();boolean q=false;for(int i=0;i<line.length();i++){char c=line.charAt(i);if(c=='"'){if(q&&i+1<line.length()&&line.charAt(i+1)=='"'){b.append('"');i++;}else q=!q;}else if(c==','&&!q){out.add(b.toString());b.setLength(0);}else b.append(c);}out.add(b.toString());return out.toArray(new String[0]);}
    void seed(){String[] n={"Nawabshah","Hyderabad","Karachi","Sukkur","Larkana","Mirpurkhas"};for(String s:n)graph.addNode(s);graph.addEdge("Nawabshah","Hyderabad",80);graph.addEdge("Nawabshah","Sukkur",160);graph.addEdge("Hyderabad","Karachi",160);graph.addEdge("Hyderabad","Mirpurkhas",70);graph.addEdge("Mirpurkhas","Karachi",190);graph.addEdge("Sukkur","Larkana",75);graph.addEdge("Larkana","Karachi",430);graph.addEdge("Hyderabad","Sukkur",230);}

    class GraphCanvas extends JPanel{Set<String> highlight=new HashSet<>();GraphCanvas(){setBackground(new Color(13,21,35));setPreferredSize(new Dimension(500,390));}protected void paintComponent(Graphics gg){super.paintComponent(gg);Graphics2D g=(Graphics2D)gg.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int n=graph.nodes.size();if(n==0){g.setColor(MUTED);g.drawString("Add nodes to visualize the network",25,35);g.dispose();return;}Map<String,Point> pos=new LinkedHashMap<>();int cx=getWidth()/2,cy=getHeight()/2,rad=Math.max(65,Math.min(getWidth(),getHeight())/2-65),i=0;for(String name:graph.nodes.keySet()){double a=2*Math.PI*i++/n-Math.PI/2;pos.put(name,new Point(cx+(int)(rad*Math.cos(a)),cy+(int)(rad*Math.sin(a))));}for(Edge e:graph.edges){Point a=pos.get(e.from),b=pos.get(e.to);if(a==null||b==null)continue;g.setStroke(new BasicStroke(highlight.contains(e.from)&&highlight.contains(e.to)?4:2));g.setColor(!e.active?RED:(highlight.contains(e.from)&&highlight.contains(e.to)?AMBER:BORDER));g.drawLine(a.x,a.y,b.x,b.y);g.setColor(MUTED);g.setFont(new Font("Segoe UI",Font.PLAIN,10));g.drawString(fmt(e.weight), (a.x+b.x)/2+3,(a.y+b.y)/2-4);}for(Map.Entry<String,Point> en:pos.entrySet()){Point a=en.getValue();g.setColor(new Color(40,145,175));g.fillOval(a.x-21,a.y-21,42,42);g.setColor(CYAN);g.setStroke(new BasicStroke(2));g.drawOval(a.x-21,a.y-21,42,42);g.setColor(Color.WHITE);g.setFont(new Font("Segoe UI",Font.BOLD,10));String s=en.getKey();FontMetrics fm=g.getFontMetrics();g.drawString(s,a.x-fm.stringWidth(s)/2,a.y+4);}g.dispose();}}

    // Manually implemented linked FIFO queue used by BFS.
    static class CustomQueue<T>{
        static class Link<T>{T value;Link<T> next;Link(T v){value=v;}}
        Link<T> front,rear;int size;
        boolean isEmpty(){return size==0;}
        void offer(T value){Link<T> n=new Link<>(value);if(rear==null)front=rear=n;else{rear.next=n;rear=n;}size++;}
        T poll(){if(front==null)return null;T value=front.value;front=front.next;if(front==null)rear=null;size--;return value;}
    }
    // Manually implemented linked LIFO stack used by iterative DFS.
    static class CustomStack<T>{
        static class Link<T>{T value;Link<T> next;Link(T v,Link<T> n){value=v;next=n;}}
        Link<T> top;int size;
        boolean isEmpty(){return size==0;}
        void push(T value){top=new Link<>(value,top);size++;}
        T pop(){if(top==null)return null;T value=top.value;top=top.next;size--;return value;}
    }

    static class Node{String id;Node(String s){id=s;}}
    static class Edge{String from,to;double weight;boolean active=true;Edge(String a,String b,double w){from=a;to=b;weight=w;}String key(){return from+" ↔ "+to;}}
    static class PathResult{boolean found;double distance;java.util.List<String> path=new ArrayList<>();}
    static class HeapItem{String node;double distance;HeapItem(String n,double d){node=n;distance=d;}}
    static class MinHeap{ArrayList<HeapItem>a=new ArrayList<>();boolean isEmpty(){return a.isEmpty();}void add(HeapItem x){a.add(x);int i=a.size()-1;while(i>0){int p=(i-1)/2;if(a.get(p).distance<=a.get(i).distance)break;swap(i,p);i=p;}}HeapItem poll(){if(a.isEmpty())return null;HeapItem r=a.get(0),last=a.remove(a.size()-1);if(!a.isEmpty()){a.set(0,last);down(0);}return r;}void down(int i){while(true){int l=i*2+1,r=l+1,m=i;if(l<a.size()&&a.get(l).distance<a.get(m).distance)m=l;if(r<a.size()&&a.get(r).distance<a.get(m).distance)m=r;if(m==i)break;swap(i,m);i=m;}}void swap(int i,int j){HeapItem t=a.get(i);a.set(i,a.get(j));a.set(j,t);}}
    static class Graph{
        LinkedHashMap<String,Node> nodes=new LinkedHashMap<>();ArrayList<Edge> edges=new ArrayList<>();Map<String,ArrayList<Edge>> adj=new LinkedHashMap<>();
        boolean addNode(String s){if(s==null||s.trim().isEmpty()||nodes.containsKey(s.trim()))return false;s=s.trim();nodes.put(s,new Node(s));adj.put(s,new ArrayList<>());return true;}
        void removeNode(String s){if(!nodes.containsKey(s))return;nodes.remove(s);adj.remove(s);edges.removeIf(e->e.from.equals(s)||e.to.equals(s));rebuild();}
        boolean addEdge(String a,String b,double w){if(!nodes.containsKey(a)||!nodes.containsKey(b)||a.equals(b)||w<0||!Double.isFinite(w)||edge(a,b)!=null)return false;Edge e=new Edge(a,b,w);edges.add(e);adj.get(a).add(e);adj.get(b).add(e);return true;}
        Edge edge(String a,String b){for(Edge e:edges)if((e.from.equals(a)&&e.to.equals(b))||(e.from.equals(b)&&e.to.equals(a)))return e;return null;}
        Edge edgeFromKey(String k){for(Edge e:edges)if(e.key().equals(k))return e;return null;}
        void removeEdge(String a,String b){Edge e=edge(a,b);if(e!=null){edges.remove(e);rebuild();}}
        void rebuild(){for(String s:nodes.keySet())adj.put(s,new ArrayList<>());for(Edge e:edges){if(adj.containsKey(e.from)&&adj.containsKey(e.to)){adj.get(e.from).add(e);adj.get(e.to).add(e);}}}
        int degree(String s){int n=0;for(Edge e:adj.getOrDefault(s,new ArrayList<>()))if(e.active)n++;return n;}
        int activeEdgeCount(){int n=0;for(Edge e:edges)if(e.active)n++;return n;}
        String other(Edge e,String s){return e.from.equals(s)?e.to:e.from;}
        java.util.List<String> bfs(String start){java.util.List<String> order=new ArrayList<>();if(!nodes.containsKey(start))return order;Set<String>seen=new HashSet<>();CustomQueue<String>q=new CustomQueue<>();q.offer(start);seen.add(start);while(!q.isEmpty()){String u=q.poll();order.add(u);for(Edge e:adj.get(u))if(e.active){String v=other(e,u);if(seen.add(v))q.offer(v);}}return order;}
        java.util.List<String> dfs(String start){java.util.List<String>order=new ArrayList<>();if(!nodes.containsKey(start))return order;Set<String>seen=new HashSet<>();CustomStack<String>st=new CustomStack<>();st.push(start);while(!st.isEmpty()){String u=st.pop();if(!seen.add(u))continue;order.add(u);java.util.List<Edge> es=new ArrayList<>(adj.get(u));for(int i=es.size()-1;i>=0;i--){Edge e=es.get(i);if(e.active){String v=other(e,u);if(!seen.contains(v))st.push(v);}}}return order;}
        PathResult dijkstra(String src,String dst){PathResult out=new PathResult();if(!nodes.containsKey(src)||!nodes.containsKey(dst))return out;Map<String,Double>d=new HashMap<>();Map<String,String>prev=new HashMap<>();for(String s:nodes.keySet())d.put(s,Double.POSITIVE_INFINITY);d.put(src,0.0);MinHeap h=new MinHeap();h.add(new HeapItem(src,0));while(!h.isEmpty()){HeapItem x=h.poll();if(x.distance>d.get(x.node))continue;if(x.node.equals(dst))break;for(Edge e:adj.get(x.node))if(e.active){String v=other(e,x.node);double nd=x.distance+e.weight;if(nd<d.get(v)){d.put(v,nd);prev.put(v,x.node);h.add(new HeapItem(v,nd));}}}if(Double.isInfinite(d.get(dst)))return out;out.found=true;out.distance=d.get(dst);String cur=dst;while(cur!=null){out.path.add(cur);cur=prev.get(cur);}Collections.reverse(out.path);return out;}
        java.util.List<java.util.List<String>> components(){java.util.List<java.util.List<String>>all=new ArrayList<>();Set<String>seen=new HashSet<>();for(String s:nodes.keySet())if(!seen.contains(s)){java.util.List<String>c=bfs(s);seen.addAll(c);all.add(c);}return all;}
        boolean isConnected(){return nodes.isEmpty()||components().size()==1;}
        static Graph generated(int n,boolean dense){Graph g=new Graph();for(int i=0;i<n;i++)g.addNode("N"+i);Random r=new Random(2026+n+(dense?1:0));for(int i=1;i<n;i++)g.addEdge("N"+(i-1),"N"+i,1+r.nextInt(100));int extras=dense?Math.min(n*(n-1)/4,Math.max(n*3,1000)):n*2;for(int k=0;k<extras;k++){int a=r.nextInt(n),b=r.nextInt(n);if(a!=b)g.addEdge("N"+a,"N"+b,1+r.nextInt(100));}return g;}
    }

    /** Matrix representation used for the required representation comparison. */
    static class MatrixGraph {
        String[] names; double[][] w; boolean[][] present; int n;
        MatrixGraph(Graph g){names=g.nodes.keySet().toArray(new String[0]);n=names.length;w=new double[n][n];present=new boolean[n][n];for(Edge e:g.edges)if(e.active){int a=index(e.from),b=index(e.to);if(a>=0&&b>=0){w[a][b]=w[b][a]=e.weight;present[a][b]=present[b][a]=true;}}}
        int index(String s){for(int i=0;i<names.length;i++)if(names[i].equals(s))return i;return -1;}
        java.util.List<String> bfs(String start){java.util.List<String> out=new ArrayList<>();int st=index(start);if(st<0)return out;boolean[]v=new boolean[n];CustomQueue<Integer>q=new CustomQueue<>();q.offer(st);v[st]=true;while(!q.isEmpty()){int x=q.poll();out.add(names[x]);for(int j=0;j<n;j++)if(present[x][j]&&!v[j]){v[j]=true;q.offer(j);}}return out;}
        java.util.List<String> dfs(String start){java.util.List<String>out=new ArrayList<>();int st=index(start);if(st<0)return out;boolean[]v=new boolean[n];CustomStack<Integer>q=new CustomStack<>();q.push(st);while(!q.isEmpty()){int x=q.pop();if(v[x])continue;v[x]=true;out.add(names[x]);for(int j=n-1;j>=0;j--)if(present[x][j]&&!v[j])q.push(j);}return out;}
        double dijkstra(String start,String end){int st=index(start),en=index(end);if(st<0||en<0)return Double.POSITIVE_INFINITY;double[]d=new double[n];boolean[]done=new boolean[n];Arrays.fill(d,Double.POSITIVE_INFINITY);d[st]=0;for(int k=0;k<n;k++){int u=-1;for(int i=0;i<n;i++)if(!done[i]&&(u<0||d[i]<d[u]))u=i;if(u<0||Double.isInfinite(d[u]))break;done[u]=true;for(int v=0;v<n;v++)if(present[u][v]&&!done[v]&&d[u]+w[u][v]<d[v])d[v]=d[u]+w[u][v];}return d[en];}
    }

    public static void main(String[]args){installTheme();SwingUtilities.invokeLater(()->new Main().setVisible(true));}
}
