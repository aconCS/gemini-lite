package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;

public interface ClientState {
    // TODO: figure out what to test for when handling
    // TODO: Possibly one unit test per State to ensure ctx.{variable} are set properly
    void handle(ClientContext ctx);
    // TODO: write unit test to ensure States transition correctly
    ClientState next(ClientContext ctx);
}