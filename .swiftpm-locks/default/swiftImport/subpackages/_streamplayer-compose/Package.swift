// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_streamplayer-compose",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_streamplayer-compose",
      type: .none,
      targets: ["_streamplayer-compose"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_streamplayer-compose",
      dependencies: [
      ]
    )
  ]
)
