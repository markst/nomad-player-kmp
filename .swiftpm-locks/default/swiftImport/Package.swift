// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "KotlinMultiplatformLinkedPackage",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "KotlinMultiplatformLinkedPackage",
      type: .none,
      targets: ["KotlinMultiplatformLinkedPackage"]
    )
  ],
  dependencies: [
    .package(path: "subpackages/_shared"),
    .package(path: "subpackages/_streamplayer"),
    .package(path: "subpackages/_streamplayer-compose")
  ],
  targets: [
    .target(
      name: "KotlinMultiplatformLinkedPackage",
      dependencies: [
        .product(name: "_shared", package: "_shared"),
        .product(name: "_streamplayer", package: "_streamplayer"),
        .product(name: "_streamplayer-compose", package: "_streamplayer-compose")
      ]
    )
  ]
)
