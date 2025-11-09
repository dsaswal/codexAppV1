package dev.dsa.codexappv1.core.tenancy;

public final class TenancyContextHolder {

    private static final ThreadLocal<TenancyContext> CONTEXT = ThreadLocal.withInitial(TenancyContext::new);

    private TenancyContextHolder() {
    }

    public static TenancyContext getContext() {
        return CONTEXT.get();
    }

    public static void setContext(TenancyContext context) {
        CONTEXT.set(context);
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
