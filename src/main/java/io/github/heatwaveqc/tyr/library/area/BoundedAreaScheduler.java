package io.github.heatwaveqc.tyr.library.area;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.IntUnaryOperator;

/** Synchronous bounded execution. Charge queried targets, not successful effects. */
public final class BoundedAreaScheduler {
    private BoundedAreaScheduler() {}
    public record Operation(String occurrence,int interval,int maxTargets,IntUnaryOperator execute) {
        public Operation {
            Objects.requireNonNull(occurrence);
            Objects.requireNonNull(execute);
            if(interval<1||maxTargets<1)throw new IllegalArgumentException("Invalid area budget");
        }
    }
    public record Settlement(int operations,int targets) {}
    /** Intervals round upward to the caller's cadence; long arithmetic prevents overflow. */
    public static boolean due(int tick,int interval,int cadence) {
        if(interval<1||cadence<1)throw new IllegalArgumentException("Invalid cadence");
        return tick % period(interval,cadence) == 0;
    }
    private static long period(int interval,int cadence) {
        return ((interval+(long)cadence-1)/cadence)*cadence;
    }
    /** Stable occurrence order, rotated each time the due operations coincide. */
    public static Settlement periodic(int tick,int cadence,int operationLimit,int targetLimit,List<Operation> operations) {
        if(cadence<1)throw new IllegalArgumentException("Invalid cadence");
        validateLimits(operationLimit,targetLimit);
        if(tick%cadence!=0)return new Settlement(0,0);
        var due=new ArrayList<Operation>();
        int round=0;
        for(var op:operations) {
            long interval=period(op.interval(),cadence);
            if(tick%interval!=0)continue;
            due.add(op);
            // GCD of elapsed period counts is the shared round, without forming an LCM.
            round=gcd((int)(tick/interval),round);
        }
        if(due.size()<2)return run(due,0,operationLimit,targetLimit);
        due.sort(Comparator.comparing(Operation::occurrence));
        return run(due,Math.floorMod(round,due.size()),operationLimit,targetLimit);
    }
    private static int gcd(int a,int b) {
        while(b!=0) {
            int remainder=a%b;
            a=b;
            b=remainder;
        }
        return a;
    }
    /** Ordered execution, without a clock or rotation. */
    public static Settlement ordered(List<Operation> operations,int operationLimit,int targetLimit) {
        validateLimits(operationLimit,targetLimit);
        return run(operations,0,operationLimit,targetLimit);
    }
    private static void validateLimits(int operationLimit,int targetLimit) {
        if(operationLimit<0||targetLimit<0)throw new IllegalArgumentException("Invalid execution limits");
    }
    private static Settlement run(List<Operation> operations,int start,int operationLimit,int targetLimit) {
        int count=0,remaining=targetLimit;
        for(int n=0;n<operations.size()&&count<operationLimit&&remaining>0;n++){
            var op=operations.get((int)((start+(long)n)%operations.size()));
            int allowed=Math.min(remaining,op.maxTargets());
            count++;
            int used=op.execute().applyAsInt(allowed);
            if(used<0||used>allowed)throw new IllegalStateException("Area operation exceeded its target budget");
            remaining-=used;
        }
        return new Settlement(count,targetLimit-remaining);
    }
}
