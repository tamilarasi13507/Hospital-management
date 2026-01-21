package com.mycompany.hospital;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class HospitalManagement extends JFrame {

    JTable table;
    JTextField txtFname, txtLname, txtPhone, txtAddress;

    JComboBox<String> cmbGender;

    // DOB
    JComboBox<String> dobDay, dobMonth, dobYear;

    // Admission Date
    JComboBox<String> admDay, admMonth, admYear;

    JButton btnAdd, btnUpdate, btnDelete, btnClear, btnRefresh;

    Color primaryColor   = new Color(52, 152, 219);
    Color secondaryColor = new Color(245, 248, 250);
    Color headerColor    = new Color(33, 150, 243);
    Color borderColor    = new Color(220, 225, 230);

    public HospitalManagement() {
        initUI();
        loadDateCombos();
        loadTable();
    }

    private Connection getCon() throws Exception {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hospital?useSSL=false&serverTimezone=UTC",
            "root",
            "root"   // change if you have password
        );
    }

    private void initUI() {
        setTitle("Hospital Management System");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10,10));
        getContentPane().setBackground(secondaryColor);

        // ===== HEADER =====
        JPanel header = new JPanel();
        header.setBackground(headerColor);
        header.setBorder(BorderFactory.createEmptyBorder(20,10,20,10));
        JLabel title = new JLabel("🏥 Hospital Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // ===== TABLE =====
        table = new JTable(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID","First Name","Last Name","Gender","DOB","Admission Date","Phone","Address"}
        ));

        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(primaryColor);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(borderColor);

        JTableHeader th = table.getTableHeader();
        th.setBackground(primaryColor);
        th.setForeground(Color.WHITE);
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane sp = new JScrollPane(table);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new TitledBorder(new LineBorder(primaryColor,2,true),"Patients List"));
        tablePanel.add(sp);

        // ===== FORM =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new TitledBorder(new LineBorder(primaryColor,2,true),"Patient Details"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8,8,8,8);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel[] labels = {
            new JLabel("First Name:"),
            new JLabel("Last Name:"),
            new JLabel("Gender:"),
            new JLabel("Date of Birth:"),
            new JLabel("Admission Date:"),
            new JLabel("Phone:"),
            new JLabel("Address:")
        };

        for(JLabel l: labels){
            l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        }

        txtFname = new JTextField(18);
        txtLname = new JTextField(18);
        txtPhone = new JTextField(18);
        txtAddress = new JTextField(18);

        cmbGender = new JComboBox<>(new String[]{"Male","Female","Other"});

        dobDay = new JComboBox<>(); dobMonth = new JComboBox<>(); dobYear = new JComboBox<>();
        admDay = new JComboBox<>(); admMonth = new JComboBox<>(); admYear = new JComboBox<>();

        Component[] fields = {
            txtFname,
            txtLname,
            cmbGender,
            datePanel(dobDay,dobMonth,dobYear),
            datePanel(admDay,admMonth,admYear),
            txtPhone,
            txtAddress
        };

        for(int i=0;i<labels.length;i++){
            g.gridx = 0; g.gridy = i;
            formPanel.add(labels[i], g);
            g.gridx = 1;
            formPanel.add(fields[i], g);
        }

        // ===== BUTTONS =====
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(secondaryColor);

        btnAdd = createButton("➕ Add", new Color(46,204,113));
        btnUpdate = createButton("✏ Update", primaryColor);
        btnDelete = createButton("🗑 Delete", new Color(231,76,60));
        btnClear = createButton("🧹 Clear", new Color(149,165,166));
        btnRefresh = createButton("🔄 Refresh", new Color(155,89,182));

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        btnPanel.add(btnRefresh);

        JPanel center = new JPanel(new BorderLayout(10,10));
        center.setBackground(secondaryColor);
        center.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        center.add(tablePanel, BorderLayout.CENTER);
        center.add(formPanel, BorderLayout.EAST);

        add(center, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // ===== EVENTS =====
        btnRefresh.addActionListener(e -> loadTable());
        btnClear.addActionListener(e -> clearForm());
        btnAdd.addActionListener(e -> addRecord());
        btnUpdate.addActionListener(e -> updateRecord());
        btnDelete.addActionListener(e -> deleteRecord());
        table.getSelectionModel().addListSelectionListener(e -> fillForm());
    }

    private JPanel datePanel(JComboBox<String> d, JComboBox<String> m, JComboBox<String> y){
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        p.setBackground(Color.WHITE);
        p.add(new JLabel("Day")); p.add(d);
        p.add(new JLabel("Month")); p.add(m);
        p.add(new JLabel("Year")); p.add(y);
        return p;
    }

    private JButton createButton(String t, Color c){
        JButton b = new JButton(t);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    // ===== LOAD DATES =====
    private void loadDateCombos(){
        for(int i=1;i<=31;i++){
            String v = String.format("%02d", i);
            dobDay.addItem(v); admDay.addItem(v);
        }

        for(int i=1;i<=12;i++){
            String v = String.format("%02d", i);
            dobMonth.addItem(v); admMonth.addItem(v);
        }

        // ✅ YEARS FROM 1950 TO 2026
        for(int i=2026;i>=1950;i--){
            String y = String.valueOf(i);
            dobYear.addItem(y);
            admYear.addItem(y);
        }
    }

    private String getDOB(){
        return dobYear.getSelectedItem()+"-"+dobMonth.getSelectedItem()+"-"+dobDay.getSelectedItem();
    }

    private String getAdmissionDate(){
        return admYear.getSelectedItem()+"-"+admMonth.getSelectedItem()+"-"+admDay.getSelectedItem();
    }

    // ===== LOAD TABLE =====
    private void loadTable(){
        DefaultTableModel m = (DefaultTableModel)table.getModel();
        m.setRowCount(0);
        try(Connection c = getCon()){
            ResultSet rs = c.createStatement().executeQuery("SELECT * FROM patients");
            while(rs.next()){
                m.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("gender"),
                    rs.getString("date_of_birth"),
                    rs.getString("admission_date"),
                    rs.getString("phone"),
                    rs.getString("address")
                });
            }
            JOptionPane.showMessageDialog(this,"Data loaded successfully!");
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    // ===== ADD =====
    private void addRecord(){
        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement(
                "INSERT INTO patients(first_name,last_name,gender,date_of_birth,admission_date,phone,address) VALUES(?,?,?,?,?,?,?)");
            p.setString(1, txtFname.getText());
            p.setString(2, txtLname.getText());
            p.setString(3, cmbGender.getSelectedItem().toString());
            p.setString(4, getDOB());
            p.setString(5, getAdmissionDate());
            p.setString(6, txtPhone.getText());
            p.setString(7, txtAddress.getText());
            p.executeUpdate();

            JOptionPane.showMessageDialog(this,"Patient added successfully!");
            loadTable();
            clearForm();
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    // ===== UPDATE =====
    private void updateRecord(){
        int r = table.getSelectedRow(); if(r==-1) return;
        int id = Integer.parseInt(table.getValueAt(r,0).toString());

        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement(
                "UPDATE patients SET first_name=?,last_name=?,gender=?,date_of_birth=?,admission_date=?,phone=?,address=? WHERE id=?");
            p.setString(1, txtFname.getText());
            p.setString(2, txtLname.getText());
            p.setString(3, cmbGender.getSelectedItem().toString());
            p.setString(4, getDOB());
            p.setString(5, getAdmissionDate());
            p.setString(6, txtPhone.getText());
            p.setString(7, txtAddress.getText());
            p.setInt(8, id);
            p.executeUpdate();

            JOptionPane.showMessageDialog(this,"Patient updated successfully!");
            loadTable();
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    // ===== DELETE =====
    private void deleteRecord(){
        int r = table.getSelectedRow(); if(r==-1) return;
        int id = Integer.parseInt(table.getValueAt(r,0).toString());

        int ok = JOptionPane.showConfirmDialog(this,"Are you sure to delete?","Confirm",JOptionPane.YES_NO_OPTION);
        if(ok != JOptionPane.YES_OPTION) return;

        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement("DELETE FROM patients WHERE id=?");
            p.setInt(1,id);
            p.executeUpdate();

            JOptionPane.showMessageDialog(this,"Patient deleted successfully!");
            loadTable();
            clearForm();
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    // ===== FILL FORM =====
    private void fillForm(){
        int r = table.getSelectedRow(); if(r==-1) return;

        txtFname.setText(table.getValueAt(r,1).toString());
        txtLname.setText(table.getValueAt(r,2).toString());
        cmbGender.setSelectedItem(table.getValueAt(r,3).toString());

        String[] dob = table.getValueAt(r,4).toString().split("-");
        dobYear.setSelectedItem(dob[0]);
        dobMonth.setSelectedItem(dob[1]);
        dobDay.setSelectedItem(dob[2]);

        String[] adm = table.getValueAt(r,5).toString().split("-");
        admYear.setSelectedItem(adm[0]);
        admMonth.setSelectedItem(adm[1]);
        admDay.setSelectedItem(adm[2]);

        txtPhone.setText(table.getValueAt(r,6).toString());
        txtAddress.setText(table.getValueAt(r,7).toString());
    }

    private void clearForm(){
        txtFname.setText("");
        txtLname.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HospitalManagement().setVisible(true));
    }
}
