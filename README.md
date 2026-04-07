# ToyMVC — Distributed MVC over Sockets with JavaFX

A minimal project showing how to split MVC across a network boundary. One button, one model (a list of verbs), one client, one server. The domain is trivial on purpose — the interesting part is the control flow.

<img width="794" height="485" alt="image" src="https://github.com/user-attachments/assets/7e290dc1-9e06-4c1b-ac74-594fe7f330bd" />


## Intro

In local MVC, the controller calls the model and updates the view directly. Everything runs in the same process, same thread (or at least same event loop).

Once the model moves to a separate process, that breaks:

- the client can't call `model.next()` anymore
- the client has to express intent as a command that travels over the network
- the server owns the model and is the only one who mutates it
- state changes have to flow back to the client
- the client has to update JavaFX on the right thread

## The full roundtrip

Forward path (client to server):

```
Button click
  -> ControllerGui.onActionButton()
  -> VirtualServer.sendCommand("NEXT")
  -> socket write
  -> VirtualView reads from socket
  -> Controller.handleCommand("NEXT")
  -> Model.next()
```

Return path (server to client):

```
Model.next() triggers ModelListener
  -> ModelListener delegates to CallBack
  -> CallBack (defined in VirtualView) writes current verb to socket
  -> ClientHandler reads from socket
  -> GuiCallBack.process(verb)
  -> ControllerGui.safeUpdateVerb(verb)
  -> Platform.runLater(...)
  -> Label updated on JavaFX Application Thread
```

The return path is the hard part. It involves a listener chain, a callback, a network hop, a thread boundary, and `Platform.runLater`.

## Callback mechanisms

The two callback mechanisms solve different problems on different sides of the network.

**Server side: `CallBack` (used by `ModelListener`)**

The model doesn't know about sockets. When `Model.next()` fires, it triggers its `ModelListener`. But the listener doesn't decide how to send the update — it delegates to a `CallBack` that the `VirtualView` provided. This way the listener stays generic and the `VirtualView` owns the decision of what to write on the wire.

**Client side: `GuiCallBack` (used by `ClientHandler`)**

The `ClientHandler` reads lines from the server on a background thread. It doesn't know about JavaFX. It calls `GuiCallBack.process(message)`, which reaches `ControllerGui.safeUpdateVerb(...)`, which wraps the actual UI mutation in `Platform.runLater(...)`. This closes the loop from network thread back to the UI thread safely.

## Threading and `Platform.runLater(...)`

Three threads matter on the client:

1. **Main thread** — launches JavaFX
2. **JavaFX Application Thread** — runs `ClientMain.start(...)`, button handlers, all UI mutations
3. **ClientHandler thread** — blocks on `readLine()` waiting for server messages

The server is single-threaded in practice: it accepts one connection and processes commands synchronously.

A listener runs on the thread that emitted the event. It does not spawn its own thread. So when `model.next()` triggers the `ModelListener`, the listener code runs on the same thread that called `model.next()`. On the client side, when `ClientHandler` calls the GUI callback, that callback runs on the network-reading thread.

This is a problem. JavaFX nodes are not thread-safe — touching a `Label` from the wrong thread causes undefined behavior or crashes. The `ClientHandler` thread cannot update the UI directly. That is what `Platform.runLater(...)` solves: `safeUpdateVerb(...)` wraps the actual label mutation in `Platform.runLater(...)`, which schedules it on the JavaFX Application Thread.

## Client controller vs server controller

They do different jobs:

- **Client controller (`ControllerGui`)** — translates UI events into domain commands (`"NEXT"`)
- **Server controller (`Controller`)** — translates domain commands into model operations (`model.next()`)

## Project structure

```
src/main/java/org/example/toymvc/
  client/
    Launcher.java              # bootstrap (workaround for JavaFX module loading)
    view/
      ClientMain.java          # loads FXML, wires VirtualServer, starts connection
      gui.fxml                 # label + button
    controller/
      ControllerGui.java       # UI events -> commands, server updates -> UI
    virtualserver/
      VirtualServer.java       # owns the socket, sends commands, spawns ClientHandler
      ClientHandler.java       # background thread reading server messages
      GuiCallBack.java         # interface: network layer -> UI layer
  server/
    ServerMain.java            # listens on port 1234, accepts one client, wires everything
    model/
      Model.java               # owns state (current verb), notifies listener on change
      verbs.java               # enum of ~150 verbs
    controller/
      Controller.java          # command -> model mutation
    listeners/
      ModelListener.java       # observer: model changed -> delegates to CallBack
      CallBack.java            # interface: listener -> VirtualView
    virtualview/
      VirtualView.java         # reads commands from socket, defines server-side callback
```

## Running it

Compile:

```bash
./mvnw -DskipTests compile
```

Run the server first, then the client. Either from IntelliJ (two run configs) or from the command line:

- Server: `org.example.toymvc.server.ServerMain`
- Client: `org.example.toymvc.client.Launcher`

## Limitations (by design)

Single client, plain text protocol, no reconnection, no serialization, no error handling. This is a teaching tool, not a framework.
