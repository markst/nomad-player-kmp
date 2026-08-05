// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_streamplayer",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_streamplayer",
      type: .none,
      targets: ["_streamplayer"]
    )
  ],
  dependencies: [
    .package(
      path: "../../../../../submodules/streamplayer-kt/streamplayer/native"
    )
  ],
  targets: [
    .target(
      name: "_streamplayer",
      dependencies: [
        .product(
          name: "StreamPlayer",
          package: "native"
        )
      ]
    )
  ]
)
