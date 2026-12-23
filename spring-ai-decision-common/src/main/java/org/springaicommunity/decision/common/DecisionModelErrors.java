/*
 * Copyright 2026 - 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springaicommunity.decision.common;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.TimeoutException;

/**
 * Classifies decision model failures for advisors that can proceed without a decision.
 */
public final class DecisionModelErrors {

	private static final String TRANSIENT_AI_EXCEPTION = "org.springframework.ai.retry.TransientAiException";

	private DecisionModelErrors() {
	}

	/**
	 * Check the failure and its causes for an I/O error, a timeout or Spring AI's
	 * {@code TransientAiException}.
	 * @param failure the decision model failure
	 * @return whether the failure is transient
	 */
	public static boolean isTransient(Throwable failure) {
		Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
		for (Throwable cause = failure; cause != null && seen.add(cause); cause = cause.getCause()) {
			if (cause instanceof IOException || cause instanceof UncheckedIOException
					|| cause instanceof TimeoutException) {
				return true;
			}
			// By name: spring-ai-retry is not a dependency of this module.
			for (Class<?> type = cause.getClass(); type != null; type = type.getSuperclass()) {
				if (TRANSIENT_AI_EXCEPTION.equals(type.getName())) {
					return true;
				}
			}
		}
		return false;
	}

}
