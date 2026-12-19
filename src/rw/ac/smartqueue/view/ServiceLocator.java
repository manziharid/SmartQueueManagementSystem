package rw.ac.smartqueue.view;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import rw.ac.smartqueue.service.BranchService;
import rw.ac.smartqueue.service.CounterService;
import rw.ac.smartqueue.service.ReportService;
import rw.ac.smartqueue.service.ServiceService;
import rw.ac.smartqueue.service.StaffProfileService;
import rw.ac.smartqueue.service.TicketService;
import rw.ac.smartqueue.service.UserAccountService;

public class ServiceLocator {

    // one PC: "127.0.0.1"   |   several PCs: the server PC's IPv4 address (same as in Server.java)
    private static final String HOST = "127.0.0.200";
    private static final int PORT = 5060; // same as RMI_PORT in Server.java
    private static Registry registry;

    private static Registry registry() throws Exception {
        if (registry == null) {
            registry = LocateRegistry.getRegistry(HOST, PORT);
        }
        return registry;
    }

    public static BranchService branch() throws Exception {
        return (BranchService) registry().lookup("BranchService");
    }

    public static ServiceService service() throws Exception {
        return (ServiceService) registry().lookup("ServiceService");
    }

    public static CounterService counter() throws Exception {
        return (CounterService) registry().lookup("CounterService");
    }

    public static StaffProfileService staff() throws Exception {
        return (StaffProfileService) registry().lookup("StaffProfileService");
    }

    public static UserAccountService user() throws Exception {
        return (UserAccountService) registry().lookup("UserAccountService");
    }

    public static TicketService ticket() throws Exception {
        return (TicketService) registry().lookup("TicketService");
    }

    public static ReportService report() throws Exception {
        return (ReportService) registry().lookup("ReportService");
    }
}