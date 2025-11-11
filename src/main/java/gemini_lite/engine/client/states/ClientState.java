package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;

public interface ClientState {
    void handle(ClientContext ctx);
    ClientState next(ClientContext ctx);
}