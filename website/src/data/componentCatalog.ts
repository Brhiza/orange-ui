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
        maven { url = uri("https://brhiza.github.io/orange-ui/maven") }
    }
}

// app/build.gradle.kts
dependencies {
    implementation("io.github.brhiza:orange-core:0.5.0-alpha03")
    implementation("io.github.brhiza:orange-glass:0.5.0-alpha03")
    implementation("io.github.brhiza:orange-ui:0.5.0-alpha03")
    implementation("io.github.brhiza:orange-preference:0.5.0-alpha03")
    implementation("io.github.brhiza:orange-navigation:0.5.0-alpha03")
}`
