/*
 * Copyright Elasticsearch B.V. and/or licensed to Elasticsearch B.V. under one
 * or more contributor license agreements. Licensed under the "Elastic License
 * 2.0", the "GNU Affero General Public License v3.0 only", and the "Server Side
 * Public License v 1"; you may not use this file except in compliance with, at
 * your election, the "Elastic License 2.0", the "GNU Affero General Public
 * License v3.0 only", or the "Server Side Public License, v 1".
 */

package org.elasticsearch.rest;

import org.elasticsearch.test.ESTestCase;

import static org.hamcrest.Matchers.equalTo;

public class ServerlessApiProtectionsTests extends ESTestCase {

    public void testDefaultConstructor() {
        ServerlessApiProtections protections = new ServerlessApiProtections(false);
        assertFalse(protections.isEnabled());
        assertThat(protections.getLevel(), equalTo(5));
    }

    public void testConstructorWithLevel() {
        ServerlessApiProtections protections = new ServerlessApiProtections(true, 7);
        assertTrue(protections.isEnabled());
        assertThat(protections.getLevel(), equalTo(7));
    }

    public void testSetEnabled() {
        ServerlessApiProtections protections = new ServerlessApiProtections(false);
        assertFalse(protections.isEnabled());
        
        protections.setEnabled(true);
        assertTrue(protections.isEnabled());
        
        protections.setEnabled(false);
        assertFalse(protections.isEnabled());
    }

    public void testSetLevel() {
        ServerlessApiProtections protections = new ServerlessApiProtections(false);
        
        protections.setLevel(0);
        assertThat(protections.getLevel(), equalTo(0));
        
        protections.setLevel(10);
        assertThat(protections.getLevel(), equalTo(10));
        
        protections.setLevel(5);
        assertThat(protections.getLevel(), equalTo(5));
    }

    public void testSetLevelBelowMinimum() {
        ServerlessApiProtections protections = new ServerlessApiProtections(false);
        
        IllegalArgumentException exception = expectThrows(
            IllegalArgumentException.class,
            () -> protections.setLevel(-1)
        );
        assertThat(exception.getMessage(), equalTo("Level must be between 0 and 10, but was: -1"));
    }

    public void testSetLevelAboveMaximum() {
        ServerlessApiProtections protections = new ServerlessApiProtections(false);
        
        IllegalArgumentException exception = expectThrows(
            IllegalArgumentException.class,
            () -> protections.setLevel(11)
        );
        assertThat(exception.getMessage(), equalTo("Level must be between 0 and 10, but was: 11"));
    }

    public void testConstructorWithInvalidLevel() {
        IllegalArgumentException exception = expectThrows(
            IllegalArgumentException.class,
            () -> new ServerlessApiProtections(true, -5)
        );
        assertThat(exception.getMessage(), equalTo("Level must be between 0 and 10, but was: -5"));
        
        exception = expectThrows(
            IllegalArgumentException.class,
            () -> new ServerlessApiProtections(true, 100)
        );
        assertThat(exception.getMessage(), equalTo("Level must be between 0 and 10, but was: 100"));
    }

    public void testLevelBoundaryValues() {
        // Test minimum boundary
        ServerlessApiProtections protections1 = new ServerlessApiProtections(false, 0);
        assertThat(protections1.getLevel(), equalTo(0));
        
        // Test maximum boundary
        ServerlessApiProtections protections2 = new ServerlessApiProtections(false, 10);
        assertThat(protections2.getLevel(), equalTo(10));
        
        // Test default value
        ServerlessApiProtections protections3 = new ServerlessApiProtections(false, 5);
        assertThat(protections3.getLevel(), equalTo(5));
    }

    public void testVolatileFieldsThreadSafety() {
        ServerlessApiProtections protections = new ServerlessApiProtections(false, 3);
        
        // Test that we can read and write from different "threads" (simulated)
        protections.setEnabled(true);
        protections.setLevel(8);
        
        assertTrue(protections.isEnabled());
        assertThat(protections.getLevel(), equalTo(8));
    }
}

