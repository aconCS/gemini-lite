package gemini_lite.client_engine.states;

import gemini_lite.client_engine.ClientContext;

public interface ClientState {
    void handle(ClientContext ctx);
    // TODO: write unit test to ensure States transition correctly
    ClientState next(ClientContext ctx);
}