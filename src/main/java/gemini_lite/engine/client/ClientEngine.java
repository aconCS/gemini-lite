package gemini_lite.engine.client;

import gemini_lite.engine.client.states.ClientState;
import gemini_lite.engine.client.states.ClosedState;
import gemini_lite.engine.client.states.ConnectingState;

public class ClientEngine {
    private final ClientContext ctx;
    private ClientState currState;

    public ClientEngine(ClientContext clientContext){
        this.ctx = clientContext;
        this.currState = new ConnectingState();
    }

    public void run(){
        while(!(currState instanceof ClosedState)){
            currState.handle(ctx);
            currState = currState.next(ctx);
        }
    }
}
