package fr.but.bibliotheque.data.async;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Runs blocking work (database, files) on a background thread and delivers the result on the
 * main thread, as Room forbids database access from the main thread.
 */
public class TaskRunner {

    private static final String TAG = "TaskRunner";

    private final Executor background;
    private final Executor main;

    /**
     * Creates a runner.
     *
     * @param background the executor running the work
     * @param main the executor delivering results
     */
    public TaskRunner(Executor background, Executor main) {
        this.background = background;
        this.main = main;
    }

    /** @return a runner using a single background thread and the Android main thread */
    public static TaskRunner createDefault() {
        ExecutorService diskIo = Executors.newSingleThreadExecutor();
        Handler mainHandler = new Handler(Looper.getMainLooper());
        return new TaskRunner(diskIo, mainHandler::post);
    }

    /**
     * Runs a task in the background.
     *
     * @param task the work to do
     * @param callback receives the result or the error on the main thread
     * @param <T> the type of the result
     */
    public <T> void run(Callable<T> task, ResultCallback<T> callback) {
        background.execute(() -> {
            try {
                T result = task.call();
                main.execute(() -> callback.onSuccess(result));
            } catch (Exception error) {
                Log.w(TAG, "Background task failed", error);
                main.execute(() -> callback.onError(error));
            }
        });
    }
}
