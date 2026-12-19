package com.android.systemui.doze;

import android.hardware.display.AmbientDisplayConfiguration;
import android.os.Trace;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import com.android.internal.util.Preconditions;
import com.android.systemui.statusbar.phone.DozeParameters;
import com.android.systemui.util.Assert;
import com.android.systemui.util.wakelock.WakeLock;
import java.io.PrintWriter;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class DozeMachine {
    static final boolean DEBUG = DozeService.DEBUG;
    private static final String REASON_CHANGE_STATE = "DozeMachine#requestState";
    private static final String REASON_HELD_FOR_STATE = "DozeMachine#heldForState";
    static final String TAG = "DozeMachine";
    private final AmbientDisplayConfiguration mConfig;
    private final Service mDozeService;
    private Part[] mParts;
    private int mPulseReason;
    private final WakeLock mWakeLock;
    private final ArrayList<State> mQueuedRequests = new ArrayList<>();
    private State mState = State.UNINITIALIZED;
    private boolean mWakeLockHeldForCurrentState = false;

    public interface Part {
        default void dump(PrintWriter printWriter) {
        }

        void transitionTo(State state, State state2);
    }

    public enum State {
        UNINITIALIZED,
        INITIALIZED,
        DOZE,
        DOZE_AOD,
        DOZE_REQUEST_PULSE,
        DOZE_PULSING,
        DOZE_PULSING_BRIGHT,
        DOZE_PULSE_DONE,
        FINISH,
        DOZE_AOD_PAUSED,
        DOZE_AOD_PAUSING;

        boolean canPulse() {
            int i = AnonymousClass1.$SwitchMap$com$android$systemui$doze$DozeMachine$State[ordinal()];
            return i == 1 || i == 2 || i == 3 || i == 4;
        }

        boolean staysAwake() {
            int i = AnonymousClass1.$SwitchMap$com$android$systemui$doze$DozeMachine$State[ordinal()];
            return i == 5 || i == 6 || i == 7;
        }

        int screenState(DozeParameters dozeParameters) {
            switch (this) {
                case DOZE:
                case DOZE_AOD_PAUSED:
                    return 1;
                case DOZE_AOD:
                case DOZE_AOD_PAUSING:
                    return 4;
                case DOZE_REQUEST_PULSE:
                case UNINITIALIZED:
                case INITIALIZED:
                    return dozeParameters.shouldControlScreenOff() ? 2 : 1;
                case DOZE_PULSING:
                case DOZE_PULSING_BRIGHT:
                    return 2;
                default:
                    return 0;
            }
        }
    }

    public DozeMachine(Service service, AmbientDisplayConfiguration ambientDisplayConfiguration, WakeLock wakeLock) {
        this.mDozeService = service;
        this.mConfig = ambientDisplayConfiguration;
        this.mWakeLock = wakeLock;
    }

    public void setParts(Part[] partArr) {
        Preconditions.checkState(this.mParts == null);
        this.mParts = partArr;
    }

    public void requestState(State state) {
        Preconditions.checkArgument(state != State.DOZE_REQUEST_PULSE);
        requestState(state, -1);
    }

    public void requestPulse(int i) {
        Preconditions.checkState(!isExecutingTransition());
        requestState(State.DOZE_REQUEST_PULSE, i);
    }

    private void requestState(State state, int i) {
        Assert.isMainThread();
        if (DEBUG) {
            Log.i(TAG, "request: current=" + this.mState + " req=" + state, new Throwable("here"));
        }
        boolean z = !isExecutingTransition();
        this.mQueuedRequests.add(state);
        if (z) {
            this.mWakeLock.acquire(REASON_CHANGE_STATE);
            for (int i2 = 0; i2 < this.mQueuedRequests.size(); i2++) {
                transitionTo(this.mQueuedRequests.get(i2), i);
            }
            this.mQueuedRequests.clear();
            this.mWakeLock.release(REASON_CHANGE_STATE);
        }
    }

    public State getState() {
        Assert.isMainThread();
        if (isExecutingTransition()) {
            throw new IllegalStateException("Cannot get state because there were pending transitions: " + this.mQueuedRequests.toString());
        }
        return this.mState;
    }

    public int getPulseReason() {
        Assert.isMainThread();
        Preconditions.checkState(this.mState == State.DOZE_REQUEST_PULSE || this.mState == State.DOZE_PULSING || this.mState == State.DOZE_PULSING_BRIGHT || this.mState == State.DOZE_PULSE_DONE, "must be in pulsing state, but is " + this.mState);
        return this.mPulseReason;
    }

    public void wakeUp() {
        this.mDozeService.requestWakeUp();
    }

    public boolean isExecutingTransition() {
        return !this.mQueuedRequests.isEmpty();
    }

    private void transitionTo(State state, int i) {
        State stateTransitionPolicy = transitionPolicy(state);
        if (DEBUG) {
            Log.i(TAG, "transition: old=" + this.mState + " req=" + state + " new=" + stateTransitionPolicy);
        }
        if (stateTransitionPolicy == this.mState) {
            return;
        }
        validateTransition(stateTransitionPolicy);
        State state2 = this.mState;
        this.mState = stateTransitionPolicy;
        DozeLog.traceState(stateTransitionPolicy);
        Trace.traceCounter(PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM, "doze_machine_state", stateTransitionPolicy.ordinal());
        updatePulseReason(stateTransitionPolicy, state2, i);
        performTransitionOnComponents(state2, stateTransitionPolicy);
        updateWakeLockState(stateTransitionPolicy);
        resolveIntermediateState(stateTransitionPolicy);
    }

    private void updatePulseReason(State state, State state2, int i) {
        if (state == State.DOZE_REQUEST_PULSE) {
            this.mPulseReason = i;
        } else if (state2 == State.DOZE_PULSE_DONE) {
            this.mPulseReason = -1;
        }
    }

    private void performTransitionOnComponents(State state, State state2) {
        for (Part part : this.mParts) {
            part.transitionTo(state, state2);
        }
        if (AnonymousClass1.$SwitchMap$com$android$systemui$doze$DozeMachine$State[state2.ordinal()] != 10) {
            return;
        }
        this.mDozeService.finish();
    }

    private void validateTransition(State state) {
        try {
            int i = AnonymousClass1.$SwitchMap$com$android$systemui$doze$DozeMachine$State[this.mState.ordinal()];
            boolean z = true;
            if (i == 8) {
                Preconditions.checkState(state == State.INITIALIZED);
            } else if (i == 10) {
                Preconditions.checkState(state == State.FINISH);
            }
            int i2 = AnonymousClass1.$SwitchMap$com$android$systemui$doze$DozeMachine$State[state.ordinal()];
            if (i2 == 6) {
                if (this.mState != State.DOZE_REQUEST_PULSE) {
                    z = false;
                }
                Preconditions.checkState(z);
            } else {
                if (i2 == 11) {
                    if (this.mState != State.DOZE_REQUEST_PULSE && this.mState != State.DOZE_PULSING && this.mState != State.DOZE_PULSING_BRIGHT) {
                        z = false;
                    }
                    Preconditions.checkState(z);
                    return;
                }
                if (i2 == 8) {
                    throw new IllegalArgumentException("can't transition to UNINITIALIZED");
                }
                if (i2 != 9) {
                    return;
                }
                if (this.mState != State.UNINITIALIZED) {
                    z = false;
                }
                Preconditions.checkState(z);
            }
        } catch (RuntimeException e) {
            throw new IllegalStateException("Illegal Transition: " + this.mState + " -> " + state, e);
        }
    }

    private State transitionPolicy(State state) {
        if (this.mState == State.FINISH) {
            return State.FINISH;
        }
        if ((this.mState == State.DOZE_AOD_PAUSED || this.mState == State.DOZE_AOD_PAUSING || this.mState == State.DOZE_AOD || this.mState == State.DOZE) && state == State.DOZE_PULSE_DONE) {
            Log.i(TAG, "Dropping pulse done because current state is already done: " + this.mState);
            return this.mState;
        }
        if (state != State.DOZE_REQUEST_PULSE || this.mState.canPulse()) {
            return state;
        }
        Log.i(TAG, "Dropping pulse request because current state can't pulse: " + this.mState);
        return this.mState;
    }

    private void updateWakeLockState(State state) {
        boolean zStaysAwake = state.staysAwake();
        if (this.mWakeLockHeldForCurrentState && !zStaysAwake) {
            this.mWakeLock.release(REASON_HELD_FOR_STATE);
            this.mWakeLockHeldForCurrentState = false;
        } else {
            if (this.mWakeLockHeldForCurrentState || !zStaysAwake) {
                return;
            }
            this.mWakeLock.acquire(REASON_HELD_FOR_STATE);
            this.mWakeLockHeldForCurrentState = true;
        }
    }

    private void resolveIntermediateState(State state) {
        int i = AnonymousClass1.$SwitchMap$com$android$systemui$doze$DozeMachine$State[state.ordinal()];
        if (i == 9 || i == 11) {
            transitionTo(this.mConfig.alwaysOnEnabled(-2) ? State.DOZE_AOD : State.DOZE, -1);
        }
    }

    public void dump(PrintWriter printWriter) {
        printWriter.print(" state=");
        printWriter.println(this.mState);
        printWriter.print(" wakeLockHeldForCurrentState=");
        printWriter.println(this.mWakeLockHeldForCurrentState);
        printWriter.print(" wakeLock=");
        printWriter.println(this.mWakeLock);
        printWriter.println("Parts:");
        for (Part part : this.mParts) {
            part.dump(printWriter);
        }
    }

    public interface Service {
        void finish();

        void requestWakeUp();

        void setDozeScreenBrightness(int i);

        void setDozeScreenState(int i);

        public static class Delegate implements Service {
            private final Service mDelegate;

            public Delegate(Service service) {
                this.mDelegate = service;
            }

            @Override // com.android.systemui.doze.DozeMachine.Service
            public void finish() {
                this.mDelegate.finish();
            }

            @Override // com.android.systemui.doze.DozeMachine.Service
            public void setDozeScreenState(int i) {
                this.mDelegate.setDozeScreenState(i);
            }

            @Override // com.android.systemui.doze.DozeMachine.Service
            public void requestWakeUp() {
                this.mDelegate.requestWakeUp();
            }

            @Override // com.android.systemui.doze.DozeMachine.Service
            public void setDozeScreenBrightness(int i) {
                this.mDelegate.setDozeScreenBrightness(i);
            }
        }
    }
}
