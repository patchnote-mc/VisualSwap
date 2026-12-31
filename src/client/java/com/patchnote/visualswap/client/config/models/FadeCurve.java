package com.patchnote.visualswap.client.config.models;

/// Alpha curves for the damage-window red overlay. `u` runs 0 -> 1 over the 10-tick window; the result is the
/// overlay alpha (1 = full red, 0 = gone). Kept as an enum so the TOML config can switch curves without a rebuild.
public enum FadeCurve
{
    LINEAR
    {
        @Override public float alpha(float u) { return 1.0f - u; }
    },
    EASE_OUT
    {
        @Override public float alpha(float u) { float inv = 1.0f - u; return inv * inv; }
    },
    SMOOTH
    {
        @Override public float alpha(float u)
        {
            float s = u * u * (3.0f - 2.0f * u);
            return 1.0f - s;
        }
    },
    EXPONENTIAL
    {
        @Override public float alpha(float u) { return (float) Math.pow(2.0, -6.0 * u); }
    },
    LATE_DROP
    {
        @Override public float alpha(float u) { return 1.0f - u * u; }
    },
    EARLY_DROP
    {
        @Override public float alpha(float u) { float inv = 1.0f - u; return inv * inv * inv; }
    };

    public abstract float alpha(float u);
}
