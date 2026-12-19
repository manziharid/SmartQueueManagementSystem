/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.smartqueue.service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Map;

public interface ReportService extends Remote {

    // CSV file content for the tickets of a branch (branchId = 0 means all branches)
    byte[] exportTicketsCsv(int branchId) throws RemoteException;

    // counts per status, total, and average waiting time in minutes
    Map<String, Long> ticketStatistics(int branchId) throws RemoteException;
}
