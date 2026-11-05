package mx.tecnm.knaplab.externo;

// Biblioteca de terceros: no se puede modificar
public final class SolverExternoILP {
    /** params: "w" double[] pesos, "v" double[] valores, "cap" Double capacidad. */
    public double[] optimize(java.util.Map<String, Object> params) {
        double[] w = (double[]) params.get("w");
        double[] v = (double[]) params.get("v");
        int c = (int) Math.floor((Double) params.get("cap"));
        int n = w.length;
        if (n > 500) throw new IllegalStateException("No converge: n > 500");
        double[][] dp = new double[n + 1][c + 1];
        for (int i = 1; i <= n; i++) {
            int wi = (int) Math.round(w[i - 1]);
            for (int k = 0; k <= c; k++) {
                dp[i][k] = dp[i - 1][k];
                if (wi <= k) dp[i][k] = Math.max(dp[i][k], dp[i - 1][k - wi] + v[i - 1]);
            }
        }
        double[] x = new double[n];
        for (int i = n, k = c; i > 0; i--) {
            if (dp[i][k] != dp[i - 1][k]) { x[i - 1] = 1.0; k -= (int) Math.round(w[i - 1]); }
        }
        return x;
    }
}
