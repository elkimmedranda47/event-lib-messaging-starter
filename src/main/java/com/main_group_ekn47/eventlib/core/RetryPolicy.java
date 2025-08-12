package com.main_group_ekn47.eventlib.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RetryPolicy {
    private int maxRetries;
    private long initialDelayMillis;
    private double backoffMultiplier;
}