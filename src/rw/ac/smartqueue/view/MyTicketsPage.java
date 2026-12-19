/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.smartqueue.view;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import rw.ac.smartqueue.exception.DuplicateRecordException;
import rw.ac.smartqueue.exception.InvalidTicketStateException;
import rw.ac.smartqueue.exception.QueueFullException;
import rw.ac.smartqueue.exception.ValidationException;
import rw.ac.smartqueue.model.Branches;
import rw.ac.smartqueue.model.Priority;
import rw.ac.smartqueue.model.Services;
import rw.ac.smartqueue.model.Tickets;
import rw.ac.smartqueue.model.UserAccounts;
/**
 *
 * @author User
 */
public class MyTicketsPage extends javax.swing.JFrame {

       private final UserAccounts currentUser;
    private DefaultTableModel model;
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm");
    private List<Tickets> shown = new ArrayList<Tickets>();
    private List<Branches> branches = new ArrayList<Branches>();
    private List<Services> services = new ArrayList<Services>();
    private Tickets selected;
    private boolean loading = true; // stops combo events while the lists are being filled
    private Timer timer;

    public MyTicketsPage() {
        this(null);
    }

    public MyTicketsPage(UserAccounts user) {
        this.currentUser = user;
        initComponents();
        setLocationRelativeTo(null);
        if (user != null) {
            String first = user.getFullName() == null ? user.getUsername()
                    : user.getFullName().split(" ")[0];
            lblInfo.setText("<html><b>Welcome, " + first + "</b><br>Phone: " + user.getPhone() + "</html>");
        }
        model = new DefaultTableModel(new Object[]{"Ticket No", "Service", "Status", "Created At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblMyTickets.setModel(model);
        loadLookups();
        loading = false;
        loadTable();

        // refresh the ticket status automatically every 10 seconds
        timer = new Timer(10000, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                loadTable(true);
            }
        });
        timer.start();
    }

    private void loadLookups() {
        try {
            branches = ServiceLocator.branch().findAll();
            services = ServiceLocator.service().findAll();

            DefaultComboBoxModel<String> bm = new DefaultComboBoxModel<String>();
            for (Branches b : branches) {
                bm.addElement(b.getName());
            }
            cmbBranch.setModel(bm);

            DefaultComboBoxModel<String> sm = new DefaultComboBoxModel<String>();
            for (Services s : services) {
                sm.addElement(s.getName() + " (" + s.getCode() + ")");
            }
            cmbService.setModel(sm);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cannot load branches and services.\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTable() {
        loadTable(false);
    }

    private void loadTable(boolean quiet) {
        int keepId = selected == null ? -1 : selected.getId();
        selected = null;
        model.setRowCount(0);
        if (currentUser == null || currentUser.getPhone() == null) {
            return;
        }
        try {
            List<Tickets> list = ServiceLocator.ticket().findByPhone(currentUser.getPhone());
            shown = list == null ? new ArrayList<Tickets>() : list;
            for (Tickets t : shown) {
                model.addRow(new Object[]{t.getTicketNumber(), t.getService().getName(),
                    t.getStatus(), fmt.format(t.getCreatedAt())});
                if (t.getId() == keepId) {
                    selected = t;
                }
            }
            if (selected == null && !shown.isEmpty()) {
                selected = shown.get(0); // the newest ticket is selected by default
            }
            if (selected != null) {
                int row = shown.indexOf(selected);
                tblMyTickets.setRowSelectionInterval(row, row);
            }
        } catch (Exception ex) {
            if (!quiet) {
                JOptionPane.showMessageDialog(this, "Cannot load your tickets.\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        showInfo(selected);
        showBranchInfo();
    }

    // the queue information box: status, counter, people ahead and estimated time
    private void showInfo(Tickets t) {
        if (t == null) {
            txtQueueInfo.setText("You have no ticket yet. Choose a branch and a service, then take a ticket.");
            return;
        }
        String counter = t.getCounter() == null ? "" : "Counter " + t.getCounter().getNumber();
        String text;
        switch (t.getStatus()) {
            case CALLED:
                text = "YOU ARE CALLED! Please go to " + counter + " now.";
                break;
            case SERVING:
                text = "You are being served at " + counter + ".";
                break;
            case DONE:
                text = "This ticket is completed. Thank you!";
                break;
            case CANCELLED:
                text = "This ticket was cancelled.";
                break;
            case NO_SHOW:
                text = "You were not present when called, so this ticket was closed.";
                break;
            default:
                text = waitingText(t);
        }
        txtQueueInfo.setText("Ticket " + t.getTicketNumber() + "\n" + text);
    }

    private String waitingText(Tickets t) {
        try {
            Map<String, Long> q = ServiceLocator.ticket().queueStatus(t.getId(), currentUser.getPhone());
            String text = "Status: WAITING\n"
                    + "People ahead of you: " + q.get("AHEAD") + "\n"
                    + "People waiting for this service: " + q.get("WAITING_TOTAL") + "\n"
                    + "Estimated waiting time: about " + q.get("ESTIMATED_MINUTES") + " minute(s)";
            if (q.get("OPEN_COUNTERS") == 0) {
                text += "\nNo counter is open for this service right now.";
            }
            return text;
        } catch (Exception ex) {
            return "Cannot read the queue status: " + ex.getMessage();
        }
    }

    // the info box under the combos: branch name, service time, waiting and available places
    private void showBranchInfo() {
        int b = cmbBranch.getSelectedIndex();
        int s = cmbService.getSelectedIndex();
        if (b < 0 || b >= branches.size()) {
            lblBranchInfo.setText("");
            return;
        }
        String text = "<html><b>" + branches.get(b).getName() + "</b>";
        if (s >= 0 && s < services.size()) {
            text += "<br>Avg. service time: " + services.get(s).getAvgServiceMinutes() + " min";
        }
        try {
            Map<String, Long> q = ServiceLocator.ticket().branchQueueInfo(branches.get(b).getId());
            text += "<br>Waiting: " + q.get("WAITING") + "  |  Available: " + q.get("AVAILABLE");
        } catch (Exception ex) {
            // leave the queue line out if the server cannot be reached
        }
        lblBranchInfo.setText(text + "</html>");
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblInfo = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cmbBranch = new javax.swing.JComboBox<>();
        cmbService = new javax.swing.JComboBox<>();
        lblBranchInfo = new javax.swing.JLabel();
        btnTake = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblMyTickets = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtQueueInfo = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 1, true));

        jPanel2.setBackground(new java.awt.Color(0, 51, 153));

        jLabel4.setBackground(new java.awt.Color(255, 255, 255));
        jLabel4.setFont(new java.awt.Font("Times New Roman", 3, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("MY TICKETS");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(288, 288, 288)
                .addComponent(jLabel4)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel4)
                .addGap(21, 21, 21))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 51), 2, true));

        jLabel2.setText("Branch: ");

        jLabel3.setText("Service:");

        cmbBranch.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbBranch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbBranchActionPerformed(evt);
            }
        });

        cmbService.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbService.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbServiceActionPerformed(evt);
            }
        });

        btnTake.setBackground(new java.awt.Color(22, 163, 74));
        btnTake.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        btnTake.setForeground(new java.awt.Color(255, 255, 255));
        btnTake.setText("TAKE TICKET");
        btnTake.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTakeActionPerformed(evt);
            }
        });

        btnCancel.setBackground(new java.awt.Color(153, 0, 0));
        btnCancel.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(255, 255, 255));
        btnCancel.setText("CANCEL SELECTED TICKET");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });

        btnRefresh.setBackground(new java.awt.Color(0, 102, 102));
        btnRefresh.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setText("REFRESH");
        btnRefresh.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        btnLogout.setBackground(new java.awt.Color(204, 0, 51));
        btnLogout.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setText("LOGOUT");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBranchInfo, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(18, 18, 18)
                        .addComponent(cmbBranch, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(18, 18, 18)
                        .addComponent(cmbService, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(btnTake, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnLogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(lblInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbBranch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(23, 23, 23)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbService, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblBranchInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(btnTake)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnCancel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnRefresh)
                .addGap(18, 18, 18)
                .addComponent(btnLogout)
                .addGap(0, 70, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 51), 2, true));

        tblMyTickets.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblMyTickets.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblMyTicketsMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblMyTickets);

        jLabel1.setText("Queue Information");

        txtQueueInfo.setColumns(20);
        txtQueueInfo.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        txtQueueInfo.setRows(5);
        jScrollPane2.setViewportView(txtQueueInfo);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 447, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbBranchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbBranchActionPerformed
        // TODO add your handling code here:
        if (loading) return;
        showBranchInfo();
    }//GEN-LAST:event_cmbBranchActionPerformed

    private void cmbServiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbServiceActionPerformed
        // TODO add your handling code here:
        if (loading) return;
        showBranchInfo();
    }//GEN-LAST:event_cmbServiceActionPerformed

    private void btnTakeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTakeActionPerformed
        // TODO add your handling code here:
        if (cmbBranch.getSelectedIndex() < 0 || cmbService.getSelectedIndex() < 0) {
            warn("Please select a branch and a service.");
            return;
        }
        try {
            Tickets t = new Tickets();
            t.setCustomerName(currentUser.getFullName());
            t.setCustomerPhone(currentUser.getPhone());
            t.setBranch(branches.get(cmbBranch.getSelectedIndex()));
            t.setService(services.get(cmbService.getSelectedIndex()));
            t.setPriority(Priority.NORMAL);
            Tickets saved = ServiceLocator.ticket().addTickets(t);
            if (saved == null) {
                JOptionPane.showMessageDialog(this, "The ticket could not be saved.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Your ticket number is " + saved.getTicketNumber(),
                    "Ticket issued", JOptionPane.INFORMATION_MESSAGE);
            selected = null;
            loadTable();
        } catch (ValidationException ex) {
            warn(ex.getMessage());
        } catch (QueueFullException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Queue full", JOptionPane.WARNING_MESSAGE);
        } catch (DuplicateRecordException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Duplicate", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTakeActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        // TODO add your handling code here:
        if (selected == null) {
            warn("Select one of your tickets in the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel ticket " + selected.getTicketNumber() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            ServiceLocator.ticket().cancelOwnTicket(selected.getId(), currentUser.getPhone());
            JOptionPane.showMessageDialog(this, "Ticket cancelled.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            loadTable();
        } catch (InvalidTicketStateException ex) {
            warn(ex.getMessage());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadTable();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            timer.stop();
            new LoginPage().setVisible(true);
            dispose();
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void tblMyTicketsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblMyTicketsMouseClicked
        // TODO add your handling code here:
        int row = tblMyTickets.getSelectedRow();
        selected = (row < 0 || row >= shown.size()) ? null : shown.get(row);
        showInfo(selected);
    }//GEN-LAST:event_tblMyTicketsMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MyTicketsPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MyTicketsPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MyTicketsPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MyTicketsPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MyTicketsPage().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnTake;
    private javax.swing.JComboBox<String> cmbBranch;
    private javax.swing.JComboBox<String> cmbService;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblBranchInfo;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JTable tblMyTickets;
    private javax.swing.JTextArea txtQueueInfo;
    // End of variables declaration//GEN-END:variables
}
