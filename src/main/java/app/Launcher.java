package app;

public final class Launcher {

    private Launcher() {
        throw new AssertionError("Bootstrap class");
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
