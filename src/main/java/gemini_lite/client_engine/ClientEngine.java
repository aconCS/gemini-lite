package gemini_lite.client_engine;

import gemini_lite.client_engine.states.ClientState;
import gemini_lite.client_engine.states.ClosedState;
import gemini_lite.client_engine.states.ConnectingState;
import gemini_lite.client_engine.states.ErrorState;

public class ClientEngine {
    private final ClientContext ctx;
    private ClientState currState;

    public ClientEngine(ClientContext clientContext){
        this.ctx = clientContext;
        this.currState = new ConnectingState();
    }

    public void run(){
        while(!(currState instanceof ClosedState) && !(currState instanceof ErrorState) && currState != null ){
            currState.handle(ctx);
            currState = currState.next(ctx);
        }
    }
}