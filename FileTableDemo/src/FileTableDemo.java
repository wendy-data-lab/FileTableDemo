import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.Timer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

// 主窗口类
public class FileTableDemo extends JFrame {
    // 左侧组件
    private JList fileList;
    private DefaultListModel listModel;
    private DefaultTableModel numTableModel;
    private JTable numTable;
    private JButton btnOpenDataFile;
    private JButton btnExportVote;
    private File currentSelectFile;
    private File DATA_FOLDER;

    // 右侧投票组件
    private JCheckBox[] voteCheck;
    private JTextField txtSelectResult;
    private JButton btnSubmitVote;
    private JButton btnClearVote;
    private DefaultTableModel voteTableModel;
    private JTable voteTable;
    private TableRowSorter sorter;
    private JComboBox cbSortOrder;
    private JLabel labTotal;

    private String[] candidateArr;
    private int[] voteArr;
    private String[] voteColArr;

    public FileTableDemo() {
        super("12-3文件表格 + 6-53多选投票统计");
        setSize(1200, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setLayout(new BoxLayout(getContentPane(), BoxLayout.X_AXIS));

        DATA_FOLDER = new File("data");
        if (!DATA_FOLDER.exists()) {
            DATA_FOLDER.mkdir();
        }

        // 数组初始化
        candidateArr = new String[4];
        candidateArr[0] = "A";
        candidateArr[1] = "B";
        candidateArr[2] = "C";
        candidateArr[3] = "D";

        voteArr = new int[4];
        voteArr[0] = 0;
        voteArr[1] = 0;
        voteArr[2] = 0;
        voteArr[3] = 0;

        voteColArr = new String[4];
        voteColArr[0] = "候选人";
        voteColArr[1] = "得票数";
        voteColArr[2] = "得票率";
        voteColArr[3] = "排名";

        // ====================== 左侧面板 ======================
        JPanel panelLeft = new JPanel(new BorderLayout(5, 5));
        listModel = new DefaultListModel();
        fileList = new JList(listModel);
        fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        FileListListener listLis = new FileListListener(this);
        fileList.addListSelectionListener(listLis);
        loadAllTxtFile();

        JScrollPane scrollList = new JScrollPane(fileList);
        scrollList.setPreferredSize(new Dimension(140, 120));
        panelLeft.add(scrollList, BorderLayout.NORTH);

        numTableModel = new SimpleTableModel(new Object[]{"整数数据"}, 0);
        numTable = new JTable(numTableModel);
        JScrollPane scrollNum = new JScrollPane(numTable);
        panelLeft.add(scrollNum, BorderLayout.CENTER);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnOpenDataFile = new JButton("打开data文件夹文件");
        OpenFileListener openLis = new OpenFileListener(this);
        btnOpenDataFile.addActionListener(openLis);

        btnExportVote = new JButton("导出投票结果到文件");
        ExportVoteListener exportLis = new ExportVoteListener(this);
        btnExportVote.addActionListener(exportLis);

        panelBtn.add(btnOpenDataFile);
        panelBtn.add(btnExportVote);
        panelLeft.add(panelBtn, BorderLayout.SOUTH);

        getContentPane().add(panelLeft);

        // ====================== 右侧投票面板【完全原版，零改动】 ======================
        JPanel panelRight = new JPanel(new BorderLayout(8, 8));
        panelRight.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        panelTop.add(new JLabel("候选人(可多选投票)："));

        voteCheck = new JCheckBox[4];
        for (int i = 0; i < 4; i++) {
            voteCheck[i] = new JCheckBox(candidateArr[i]);
            VoteCheckListener checkLis = new VoteCheckListener(this);
            voteCheck[i].addActionListener(checkLis);
            panelTop.add(voteCheck[i]);
        }

        panelTop.add(new JLabel(" 选择结果："));
        txtSelectResult = new JTextField(5);
        txtSelectResult.setEditable(false);
        panelTop.add(txtSelectResult);

        btnSubmitVote = new JButton("提交本轮投票");
        SubmitVoteListener voteLis = new SubmitVoteListener(this);
        btnSubmitVote.addActionListener(voteLis);
        panelTop.add(btnSubmitVote);

        btnClearVote = new JButton("清空所有投票记录");
        ClearVoteListener clearLis = new ClearVoteListener(this);
        btnClearVote.addActionListener(clearLis);
        panelTop.add(btnClearVote);

        panelTop.add(new JLabel(" 排序："));
        cbSortOrder = new JComboBox();
        cbSortOrder.addItem("升序");
        cbSortOrder.addItem("降序");
        SortListener sortLis = new SortListener(this);
        cbSortOrder.addActionListener(sortLis);
        panelTop.add(cbSortOrder);
        panelRight.add(panelTop, BorderLayout.NORTH);

        voteTableModel = new VoteTableModel(voteColArr, 0);
        voteTable = new JTable(voteTableModel);
        sorter = new TableRowSorter(voteTableModel);
        voteTable.setRowSorter(sorter);
        refreshVoteTable();
        JScrollPane scrollVote = new JScrollPane(voteTable);
        panelRight.add(scrollVote, BorderLayout.CENTER);

        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labTotal = new JLabel("总票数：" + getTotalVote());
        panelBottom.add(labTotal);
        panelRight.add(panelBottom, BorderLayout.SOUTH);
        getContentPane().add(panelRight);

        setVisible(true);
    }

    // 清空所有投票记录
    public void clearAllVote() {
        for (int i = 0; i < 4; i++) {
            voteArr[i] = 0;
        }
        txtSelectResult.setText("");
        refreshVoteTable();
        refreshTotalLabel();
        JOptionPane.showMessageDialog(this, "已清空全部投票记录！");
    }

    // 刷新总票数标签
    public void refreshTotalLabel() {
        labTotal.setText("总票数：" + getTotalVote());
    }

    // 导出投票数据（修复写入，放弃自动读取，演示手动点击刷新）
    public void exportVoteDataToFile() {
        if (currentSelectFile == null) {
            JOptionPane.showMessageDialog(this, "请先在左侧列表选中一个txt文件！");
            return;
        }
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(currentSelectFile), true);
            pw.println("=====投票统计结果=====");
            for (int i = 0; i < candidateArr.length; i++) {
                pw.println("候选人" + candidateArr[i] + "：" + voteArr[i] + "票");
            }
            pw.println("总票数：" + getTotalVote());
            pw.println("======================");
            pw.flush();
            JOptionPane.showMessageDialog(this, "投票结果已保存到文件！\n请重新点击左侧文件查看内容");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "导出失败：" + e.getMessage());
        } finally {
            if (pw != null) {
                pw.close();
            }
        }
    }

    // 打开data文件夹文件
    public void openOnlyDataFolder() {
        JFileChooser chooser = new JFileChooser(DATA_FOLDER);
        chooser.setCurrentDirectory(DATA_FOLDER);
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("仅txt整数文件", "txt"));

        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File selFile = chooser.getSelectedFile();
            String dataAbs = DATA_FOLDER.getAbsolutePath();
            String fileParentAbs = selFile.getParentFile().getAbsolutePath();
            if (!fileParentAbs.equals(dataAbs)) {
                JOptionPane.showMessageDialog(this, "只能选择data文件夹内的文件！");
                return;
            }
            readFileToNumTable(selFile);
        }
    }

    // 加载data下所有txt（原版无改动）
    public void loadAllTxtFile() {
        File[] allFile = DATA_FOLDER.listFiles();
        if (allFile == null) {
            return;
        }
        listModel.clear();
        for (int i = 0; i < allFile.length; i++) {
            File f = allFile[i];
            String name = f.getName();
            if (name.endsWith(".txt")) {
                listModel.addElement(name);
            }
        }
    }

    // 【彻底重写读取方法，修复定时器失效问题】
    public void readFileToNumTable(File file) {
        currentSelectFile = file;
        // 清空表格
        numTableModel.setRowCount(0);
        // 先完整读取全部文本存入数组
        String[] lines = new String[1000];
        int count = 0;
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                String trimLine = line.trim();
                if (!trimLine.equals("")) {
                    lines[count] = trimLine;
                    count++;
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "读取异常：" + ex.getMessage());
            return;
        } finally {
            try {
                if (br != null) br.close();
            } catch (IOException e) {}
        }
        // 无有效内容直接返回，无弹窗
        if (count == 0) return;
        // 启动定时器逐行加载
        Timer timer = new Timer(500, new FileTableTimerListener(numTableModel, lines, count));
        timer.setInitialDelay(0);
        timer.start();
    }

    // 提交投票
    public void submitVote() {
        int[] temp = new int[4];
        temp[0] = 0;
        temp[1] = 0;
        temp[2] = 0;
        temp[3] = 0;
        for (int i = 0; i < 4; i++) {
            if (voteCheck[i].isSelected()) {
                temp[i] = 1;
            }
        }
        for (int i = 0; i < 4; i++) {
            voteArr[i] = voteArr[i] + temp[i];
        }
        for (int i = 0; i < 4; i++) {
            voteCheck[i].setSelected(false);
        }
        updateSelectText();
        refreshVoteTable();
        refreshTotalLabel();
    }

    // 更新选择结果文本框
    public void updateSelectText() {
        String sb = "";
        for (int i = 0; i < 4; i++) {
            if (voteCheck[i].isSelected()) {
                sb = sb + candidateArr[i] + " ";
            }
        }
        txtSelectResult.setText(sb);
    }

    // 刷新投票表格（右侧原版，一次性加载）
    public void refreshVoteTable() {
        voteTableModel.setRowCount(0);
        int total = getTotalVote();
        for (int i = 0; i < 4; i++) {
            double rate = 0.0;
            if (total != 0) {
                rate = (double) voteArr[i] / total;
            }
            String rateStr = String.format("%.2f%%", rate);
            int rank = 1;
            for (int j = 0; j < 4; j++) {
                if (voteArr[j] > voteArr[i]) {
                    rank = rank + 1;
                }
            }
            voteTableModel.addRow(new Object[]{candidateArr[i], voteArr[i], rateStr, rank});
        }
    }

    // 计算总票数
    public int getTotalVote() {
        int sum = 0;
        for (int i = 0; i < 4; i++) {
            sum = sum + voteArr[i];
        }
        return sum;
    }

    // 排序
    public void sortVoteTable() {
        String sel = (String) cbSortOrder.getSelectedItem();
        if (sel.equals("升序")) {
            sorter.setSortKeys(java.util.List.of(new RowSorter.SortKey(1, SortOrder.ASCENDING)));
        } else {
            sorter.setSortKeys(java.util.List.of(new RowSorter.SortKey(1, SortOrder.DESCENDING)));
        }
    }

    public static void main(String[] args) {
        new FileTableDemo();
    }
}

// ====================== 全部独立外部监听器（无内部/匿名类） ======================
// 【修复定时器：直接传入表格模型，不再依赖主窗口，彻底解决空白】
class FileTableTimerListener implements ActionListener {
    private DefaultTableModel tableModel;
    private String[] lineArr;
    private int totalCnt;
    private int index;

    public FileTableTimerListener(DefaultTableModel model, String[] arr, int cnt) {
        tableModel = model;
        lineArr = arr;
        totalCnt = cnt;
        index = 0;
    }

    public void actionPerformed(ActionEvent e) {
        Timer t = (Timer) e.getSource();
        if (index >= totalCnt) {
            t.stop();
            return;
        }
        tableModel.addRow(new Object[]{lineArr[index]});
        index++;
    }
}

// 文件列表监听
class FileListListener implements ListSelectionListener {
    private FileTableDemo frame;
    public FileListListener(FileTableDemo f) {
        frame = f;
    }
    public void valueChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        String name = (String) frame.fileList.getSelectedValue();
        if (name != null) {
            File target = new File("data/" + name);
            frame.readFileToNumTable(target);
        }
    }
}

// 打开文件按钮监听
class OpenFileListener implements ActionListener {
    private FileTableDemo frame;
    public OpenFileListener(FileTableDemo f) {
        frame = f;
    }
    public void actionPerformed(ActionEvent e) {
        frame.openOnlyDataFolder();
    }
}

// 导出投票按钮监听
class ExportVoteListener implements ActionListener {
    private FileTableDemo frame;
    public ExportVoteListener(FileTableDemo f) {
        frame = f;
    }
    public void actionPerformed(ActionEvent e) {
        frame.exportVoteDataToFile();
    }
}

// 复选框选择监听
class VoteCheckListener implements ActionListener {
    private FileTableDemo frame;
    public VoteCheckListener(FileTableDemo f) {
        frame = f;
    }
    public void actionPerformed(ActionEvent e) {
        frame.updateSelectText();
    }
}

// 提交投票按钮监听
class SubmitVoteListener implements ActionListener {
    private FileTableDemo frame;
    public SubmitVoteListener(FileTableDemo f) {
        frame = f;
    }
    public void actionPerformed(ActionEvent e) {
        frame.submitVote();
    }
}

// 清空投票独立监听器
class ClearVoteListener implements ActionListener {
    private FileTableDemo frame;
    public ClearVoteListener(FileTableDemo f) {
        frame = f;
    }
    public void actionPerformed(ActionEvent e) {
        frame.clearAllVote();
    }
}

// 排序下拉框监听
class SortListener implements ActionListener {
    private FileTableDemo frame;
    public SortListener(FileTableDemo f) {
        frame = f;
    }
    public void actionPerformed(ActionEvent e) {
        frame.sortVoteTable();
    }
}

// 左侧文件表格模型
class SimpleTableModel extends DefaultTableModel {
    public SimpleTableModel(Object[] cols, int row) {
        super(cols, row);
    }
    public boolean isCellEditable(int r, int c) {
        return true;
    }
}

// 右侧投票表格
class VoteTableModel extends DefaultTableModel {
    public VoteTableModel(Object[] cols, int row) {
        super(cols, row);
    }
    public boolean isCellEditable(int r, int c) {
        return false;
    }
}