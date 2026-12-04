package com.williamcallahan.tui4j.compat.bubbles.progress;

import com.williamcallahan.tui4j.compat.bubbletea.Command;
import com.williamcallahan.tui4j.compat.bubbletea.Message;
import com.williamcallahan.tui4j.compat.bubbletea.Model;
import com.williamcallahan.tui4j.compat.bubbletea.UpdateResult;
import com.williamcallahan.tui4j.compat.lipgloss.Style;
import com.williamcallahan.tui4j.compat.lipgloss.color.ColorProfile;
import com.williamcallahan.tui4j.compat.lipgloss.color.RGB;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Progress bar bubble with gradient support.
 * <p>
 * Port of {@code bubbles/progress}.
 * Upstream: bubbles/progress/progress.go
 * Visualizes a percentage value, optionally using a spring animation for smooth transitions.
 * <p>
 * Rendering is delegated to {@link ProgressRenderer};
 * animation lifecycle is delegated to {@link ProgressAnimator}.
 */
public class Progress implements Model {

    private static final AtomicInteger LAST_ID = new AtomicInteger(0);

    private final int id;
    private int tag;

    private int width;
    private char full;
    private char empty;
    private String fullColor;
    private String emptyColor;
    private boolean showPercentage;
    private String percentFormat;
    private Style percentageStyle;

    private final ProgressRenderer renderer;
    private final ProgressAnimator animator;

    /** Creates a progress model with default settings. */
    public Progress() {
        this.id = nextId();
        this.width = 40;
        this.full = '█';
        this.fullColor = "#7571F9";
        this.empty = '░';
        this.emptyColor = "#606060";
        this.showPercentage = true;
        this.percentFormat = " %3.0f%%";
        this.percentageStyle = Style.newStyle();
        this.renderer = new ProgressRenderer();
        this.animator = new ProgressAnimator();
    }

    private static int nextId() {
        return LAST_ID.incrementAndGet();
    }

    /**
     * Sets the total width budget, including percentage text. The label is not truncated;
     * the bar assumes each fill character occupies one terminal column.
     * @param width total width budget in terminal columns
     * @return this model for chaining
     */
    public Progress withWidth(int width) {
        this.width = width;
        return this;
    }

    /**
     * Sets the filled character.
     * @param full character for the filled portion
     * @return this model for chaining
     */
    public Progress withFull(char full) {
        this.full = full;
        return this;
    }

    /**
     * Sets the empty character.
     * @param empty character for the unfilled portion
     * @return this model for chaining
     */
    public Progress withEmpty(char empty) {
        this.empty = empty;
        return this;
    }

    /**
     * Sets the filled color (disables gradient).
     * @param fullColor flat fill color, or null for no flat color
     * @return this model for chaining
     */
    public Progress withFullColor(String fullColor) {
        this.fullColor = fullColor;
        renderer.disableRamp();
        return this;
    }

    /**
     * Sets the empty color.
     * @param emptyColor empty-cell color, or null for no color
     * @return this model for chaining
     */
    public Progress withEmptyColor(String emptyColor) {
        this.emptyColor = emptyColor;
        return this;
    }

    /**
     * Disables percentage display.
     * @return this model for chaining
     */
    public Progress withoutPercentage() {
        this.showPercentage = false;
        return this;
    }

    /**
     * Sets whether to show percentage text.
     * @param showPercentage whether to display the percentage
     * @return this model for chaining
     */
    public Progress withShowPercentage(boolean showPercentage) {
        this.showPercentage = showPercentage;
        return this;
    }

    /**
     * Sets the format string passed to {@link String#format(String, Object...)} with
     * a double percentage-point value (fraction multiplied by 100).
     * @param percentFormat non-null format string, used only when percentage display is enabled
     * @return this model for chaining
     */
    public Progress withPercentFormat(String percentFormat) {
        this.percentFormat = percentFormat;
        return this;
    }

    /**
     * Sets the style for percentage text.
     * @param percentageStyle style applied to the percentage text, or null for no styling
     * @return this model for chaining
     */
    public Progress withPercentageStyle(Style percentageStyle) {
        this.percentageStyle = percentageStyle;
        return this;
    }

    /**
     * Applies the default gradient.
     * @return this model for chaining
     */
    public Progress withDefaultGradient() {
        return withGradient("#5A56E0", "#EE6FF8");
    }

    /**
     * Configures a gradient across the whole bar, of which the filled cells show a prefix.
     * @param colorA starting RGB color as three- or six-digit hex
     * @param colorB ending RGB color as three- or six-digit hex
     * @return this model for chaining
     */
    public Progress withGradient(String colorA, String colorB) {
        return setRamp(colorA, colorB, false);
    }

    /**
     * Applies the default scaled gradient.
     * @return this model for chaining
     */
    public Progress withDefaultScaledGradient() {
        return withScaledGradient("#5A56E0", "#EE6FF8");
    }

    /**
     * Configures a gradient scaled across the filled cells. A single filled cell uses
     * the midpoint, as it also does for an unscaled gradient.
     * @param colorA starting RGB color as three- or six-digit hex
     * @param colorB ending RGB color as three- or six-digit hex
     * @return this model for chaining
     */
    public Progress withScaledGradient(String colorA, String colorB) {
        return setRamp(colorA, colorB, true);
    }

    private Progress setRamp(String colorA, String colorB, boolean scaled) {
        RGB a = ProgressRenderer.parseColor(colorA);
        RGB b = ProgressRenderer.parseColor(colorB);
        renderer.setRamp(a, b, scaled);
        return this;
    }

    /**
     * Sets spring animation parameters.
     *
     * @param frequency angular frequency in radians per second
     * @param damping dimensionless damping ratio (1 is critically damped)
     */
    public void setSpringOptions(double frequency, double damping) {
        animator.setSpringOptions(frequency, damping);
    }

    /**
     * Returns whether spring options have been customized.
     * @return whether custom spring options have been set
     */
    public boolean isSpringCustomized() {
        return animator.isSpringCustomized();
    }

    /**
     * Sets the color profile override for bar cells, not the percentage style renderer.
     * @param colorProfile bar color profile, or null to clear the override
     */
    public void setColorProfile(ColorProfile colorProfile) {
        renderer.setColorProfile(colorProfile);
    }

    /**
     * Returns the progress model id.
     * @return this model’s animation identifier
     */
    public int id() {
        return id;
    }

    /**
     * Returns the total width budget, including percentage text.
     * @return width budget in terminal columns
     */
    public int width() {
        return width;
    }

    /**
     * Sets the total width budget; see {@link #withWidth(int)}.
     * @param width width budget in terminal columns
     */
    public void setWidth(int width) {
        this.width = width;
    }

    /**
     * Returns the filled character.
     * @return character used for the filled portion
     */
    public char full() {
        return full;
    }

    /**
     * Returns the empty character.
     * @return character used for the unfilled portion
     */
    public char empty() {
        return empty;
    }

    /**
     * Returns the stored flat fill color, independent of any active gradient.
     * @return flat fill color string, possibly null
     */
    public String fullColor() {
        return fullColor;
    }

    /**
     * Returns the stored empty color.
     * @return empty color string, possibly null
     */
    public String emptyColor() {
        return emptyColor;
    }

    /**
     * Returns whether percentage display is enabled.
     * @return whether percentage display is enabled
     */
    public boolean showPercentage() {
        return showPercentage;
    }

    /**
     * Returns the percent format string.
     * @return format string used to render the percentage
     */
    public String percentFormat() {
        return percentFormat;
    }

    /**
     * Returns the target percent value.
     * @return target progress fraction
     */
    public double percent() {
        return animator.targetPercent();
    }

    /**
     * Returns the target percent value.
     * @return target progress fraction
     */
    public double targetPercent() {
        return animator.targetPercent();
    }

    /**
     * Returns the current animation tag.
     * @return tag identifying the current animation
     */
    public int tag() {
        return tag;
    }

    /**
     * Returns the raw spring position, which can overshoot the target.
     * @return current spring position as a fraction
     */
    public double percentShown() {
        return animator.percentShown();
    }

    /**
     * Tests spring position and signed velocity against their stopping tolerances;
     * this does not indicate whether a frame command is scheduled.
     * @return whether the spring is outside its stopping tolerances
     */
    public boolean isAnimating() {
        return animator.isAnimating();
    }

    @Override
    public Command init() {
        return null;
    }

    @Override
    public UpdateResult<Progress> update(Message msg) {
        if (msg instanceof SetPercentMessage setMsg) {
            return UpdateResult.from(this, setPercent(setMsg.percent()));
        }
        if (msg instanceof FrameMessage frameMsg) {
            return animator.handleFrame(this, frameMsg.id(), frameMsg.tag());
        }
        return UpdateResult.from(this);
    }

    @Override
    public String view() {
        return viewAs(animator.percentShown());
    }

    /**
     * Renders the bar at the given progress fraction.
     * @param percent finite fraction from {@code 0.0} (empty) to {@code 1.0} (full)
     * @return rendered bar followed by the percentage label when enabled
     */
    public String viewAs(double percent) {
        return renderer.viewAs(percent, width, full, fullColor,
                empty, emptyColor, showPercentage, percentFormat, percentageStyle);
    }

    /**
     * Clamps the target to 0–1 and returns a command for the next animation frame.
     *
     * @param p target progress fraction
     * @return animation command
     */
    public Command setPercent(double p) {
        this.tag++;
        return animator.setPercent(p, id, tag);
    }

    /**
     * Increments the target percent.
     *
     * @param v change as a fraction of the full scale
     * @return animation command
     */
    public Command incrPercent(double v) {
        return setPercent(animator.targetPercent() + v);
    }

    /**
     * Decrements the target percent.
     *
     * @param v change as a fraction of the full scale
     * @return animation command
     */
    public Command decrPercent(double v) {
        return setPercent(animator.targetPercent() - v);
    }
}
