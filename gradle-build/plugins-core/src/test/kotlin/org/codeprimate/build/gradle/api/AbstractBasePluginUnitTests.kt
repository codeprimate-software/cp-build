/*
 * Copyright 2011-Present Author or Authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.codeprimate.build.gradle.api

import org.assertj.core.api.Assertions.assertThat
import org.gradle.api.Project
import org.gradle.api.tasks.TaskContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.mock
import org.mockito.Mockito.spy
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.kotlin.eq

/**
 * Unit Tests for [AbstractBasePlugin].
 *
 * @author John Blum
 * @see AbstractBasePlugin
 * @see org.junit.jupiter.api.Test
 * @see org.mockito.Mockito
 * @since 4.0.0
 */
class AbstractBasePluginUnitTests {

    @Test
    fun applyCallsApplyPluginsRegisterTasksAndConfigureBuild() {

        val mockProject = mock(Project::class.java)
        val mockTaskContainer = mock(TaskContainer::class.java)
        val testPlugin = spy(TestPlugin())

        doReturn(mockTaskContainer).`when`(mockProject).tasks

        doAnswer { invocation ->
            val taskName: String = invocation.arguments[0] as String
            val mockTaskProvider = mock(TaskProvider::class.java)
            doReturn(taskName).`when`(mockTaskProvider).name
            mockTaskProvider
        }.`when`(mockTaskContainer).register(anyString(), any())

        testPlugin.apply(mockProject)

        verify(testPlugin, times(1)).apply(eq(mockProject))
        verify(testPlugin, times(1)).applyPlugins(eq(mockProject))
        verify(testPlugin, times(1)).registerTasks(eq(mockProject))
        verify(testPlugin, times(1)).configureBuild(eq(mockProject))
    }

    @Test
    fun abstractBasePluginRegistersPrintTasks() {

        val project = ProjectBuilder.builder().build()

        project.plugins.apply(TestPlugin::class.java)

        assertThat(project.tasks.findByName("printPlugins")).isNotNull
        assertThat(project.tasks.findByName("printRepositories")).isNotNull
        assertThat(project.tasks.findByName("printPublishingRepositories")).isNotNull
    }

    class TestPlugin : AbstractBasePlugin()

}
