package com.amazon.a11y.Model;

import java.util.HashSet;
import java.util.Set;

public class AuditContext {
   private final Set<String> seenIds = new HashSet<>(); //temportary set for every screen
    public Boolean registerNodeId(String id)
    {
        return seenIds.add(id); //checking if it already there if so returns a false;
    }
     
}
