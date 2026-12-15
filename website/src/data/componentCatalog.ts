import { NAV_AND_DISPLAY_COMPONENTS, type ComponentSpec } from './catalogNavAndDisplay'
import { INPUT_AND_OVERLAY_COMPONENTS } from './catalogInputAndOverlay'
import { PRO_KIT_COMPONENTS } from './catalogPro'

export type { ComponentSpec }

export const COMPONENT_LIST: ComponentSpec[] = [
  ...NAV_AND_DISPLAY_COMPONENTS,
  ...INPUT_AND_OVERLAY_COMPONENTS,
  ...PRO_KIT_COMPONENTS,
]

export const GRADLE_SNIPPET = `// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.github.Brhiza.orange-ui:orange-core:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-glass:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-ui:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-preference:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-navigation:0.5.0-alpha01")
}`
