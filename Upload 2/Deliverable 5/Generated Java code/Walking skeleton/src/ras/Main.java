package ras;

import ras.dataaccess.AssistanceRequestDA;
import ras.dataaccess.ShiftSupervisorDA;
import ras.domain.SupervisorAlertHandler;
import ras.view.SupervisorAlertWindow;

/** Walking skeleton: UC13 runs once through the view, domain and data access layers. */
public class Main {

    public static void main(String[] args) {
        SupervisorAlertHandler handler = new SupervisorAlertHandler(new SupervisorAlertWindow(), new AssistanceRequestDA(), new ShiftSupervisorDA());

        System.out.println("First check:");
        handler.checkWaitingRequests();
        System.out.println("Second check (the same request is not alerted again):");
        handler.checkWaitingRequests();
    }
}
