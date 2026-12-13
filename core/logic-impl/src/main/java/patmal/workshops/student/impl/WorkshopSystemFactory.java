package patmal.workshops.student.impl;

import patmal.workshops.api.logic.WorkshopSystem;
import patmal.workshops.student.impl.logic.WorkshopSystemImpl;

public final class WorkshopSystemFactory
{
    private WorkshopSystemFactory()
    {
    }

    public static WorkshopSystem create()
    {
        return new WorkshopSystemImpl();
    }
}
