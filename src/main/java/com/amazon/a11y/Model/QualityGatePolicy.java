package com.amazon.a11y.Model;

public record QualityGatePolicy(int maxCritical,int maxWarnings) { //when creating object for this we need to pass the maxcritical and maxwarnings as parameters
    public QualityGatePolicy
    {
        if(maxCritical<0 || maxWarnings<0)
        {
            throw new IllegalArgumentException("maxCritical and maxWarnings must be non-negative");
        }
    }
    public static QualityGatePolicy defaultPolicy()// static means you call it directly on the class name—QualityGatePolicy.defaultPolicy()—without creating an object first.
    {
        return new QualityGatePolicy(0, Integer.MAX_VALUE);
    }
    public static QualityGatePolicy strictPolicy()
    {
        return new QualityGatePolicy(0, 0);
    }
    public boolean evaluate(long criticalCount, long warningCount)
    {
        return (criticalCount<=maxCritical && warningCount<=maxWarnings);
    }
}
