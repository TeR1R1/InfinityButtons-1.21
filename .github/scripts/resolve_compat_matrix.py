#!/usr/bin/env python3
"""Dynamically resolve the multi-mod compatibility GameTest matrix from versions/*/gradle.properties.

Keep COMPAT_RUNTIME_GROUPS and COMPAT_RUNTIME_REQUIRED_PROPS aligned with
compatRuntimeGroups and compatRuntimeCatalog in build.gradle.
"""

from __future__ import annotations

import argparse
import json
import os
from pathlib import Path
import sys

LOADER_ORDER = ("neoforge", "fabric")

COMPAT_RUNTIME_GROUPS: dict[str, tuple[str, ...]] = {
    "utility": ("jade", "jei", "emi", "rei", "wthit", "sable", "top"),
    "content-tech": ("create", "supplementaries", "toms_storage"),
    "content-world": ("biomesoplenty", "twilightforest"),
    "content-decor": ("farmersdelight", "mynethersdelight", "handcrafted", "another_furniture", "exposure"),
    "content-adventure": ("aether", "deeperdarker", "waystones", "lootr"),
}

# Maps loader -> mod key -> tuple of required non-empty gradle.properties keys.
# A value of None indicates the mod is unsupported on that loader.
COMPAT_RUNTIME_REQUIRED_PROPS: dict[str, dict[str, tuple[str, ...] | None]] = {
    "neoforge": {
        "jade": ("jade_version",),
        "jei": ("jei_version",),
        "emi": ("emi_version",),
        "rei": ("rei_version",),
        "wthit": ("wthit_version",),
        "sable": ("sable_companion_version",),
        "top": ("top_version",),
        "create": ("create_runtime_version",),
        "biomesoplenty": ("biomesoplenty_version", "terrablender_version", "glitchcore_version"),
        "supplementaries": ("supplementaries_version", "moonlight_version"),
        "farmersdelight": ("farmersdelight_version",),
        "handcrafted": ("handcrafted_version", "resourceful_lib_version"),
        "mynethersdelight": ("mynethersdelight_version", "farmersdelight_version"),
        "twilightforest": ("twilightforest_version",),
        "aether": ("aether_version", "accessories_version", "owo_lib_version"),
        "another_furniture": ("another_furniture_version",),
        "deeperdarker": ("deeperdarker_version",),
        "exposure": ("exposure_version",),
        "waystones": ("waystones_version", "balm_version"),
        "toms_storage": ("toms_storage_version",),
        "lootr": ("lootr_version",),
    },
    "fabric": {
        "jade": ("jade_version",),
        "jei": ("jei_version",),
        "emi": ("emi_version",),
        "rei": ("rei_version",),
        "wthit": ("wthit_version",),
        "sable": ("sable_companion_version",),
        "top": None,
        "create": None,
        "biomesoplenty": ("biomesoplenty_version", "terrablender_version", "glitchcore_version"),
        "supplementaries": ("supplementaries_version", "moonlight_version"),
        "farmersdelight": ("farmersdelight_version",),
        "handcrafted": ("handcrafted_version", "resourceful_lib_version"),
        "mynethersdelight": ("mynethersdelight_version", "farmersdelight_version"),
        "twilightforest": None,
        "aether": ("aether_version", "accessories_version", "owo_lib_version", "forge_config_api_port_version"),
        "another_furniture": ("another_furniture_version",),
        "deeperdarker": ("deeperdarker_version", "kyanite_portals_version", "owo_lib_version"),
        "exposure": ("exposure_version", "forge_config_api_port_version"),
        "waystones": ("waystones_version", "balm_version"),
        "toms_storage": ("toms_storage_version", "cloth_config_version"),
        "lootr": ("lootr_version", "cloth_config_version"),
    },
}


def version_sort_key(mc_version: str) -> tuple[tuple[int, str], ...]:
    parts: list[tuple[int, str]] = []
    for token in mc_version.split("."):
        if token.isdigit():
            parts.append((0, f"{int(token):010d}"))
        else:
            parts.append((1, token))
    return tuple(parts)


def parse_gradle_properties(path: Path) -> dict[str, str]:
    props: dict[str, str] = {}
    for raw_line in path.read_text(encoding="utf-8").splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#") or line.startswith("!"):
            continue
        if "=" in line:
            key, value = line.split("=", 1)
        elif ":" in line:
            key, value = line.split(":", 1)
        else:
            continue
        key = key.strip()
        value = value.strip()
        if key and value:
            props[key] = value
    return props


def is_mod_configured(mc_version: str, loader: str, mod_key: str, props: dict[str, str]) -> bool:
    loader_rules = COMPAT_RUNTIME_REQUIRED_PROPS.get(loader)
    if loader_rules is None:
        return False
    required_props = loader_rules.get(mod_key)
    if required_props is None:
        return False
    # Mirrors build.gradle: Fabric 1.21.4 explicitly skips JEI.
    if loader == "fabric" and mod_key == "jei" and mc_version == "1.21.4":
        return False
    return all(bool(props.get(prop_name)) for prop_name in required_props)


def discover_supported_groups(versions_dir: Path) -> tuple[list[str], dict[tuple[str, str], list[str]]]:
    targets: dict[tuple[str, str], list[str]] = {}
    mc_versions_set: set[str] = set()

    if not versions_dir.is_dir():
        return [], {}

    for props_path in sorted(versions_dir.glob("*/gradle.properties")):
        target_name = props_path.parent.name
        if "-" not in target_name:
            continue
        mc_version, loader = target_name.rsplit("-", 1)
        if loader not in LOADER_ORDER or not mc_version:
            continue
        props = parse_gradle_properties(props_path)
        supported: list[str] = []
        for group_name, mod_keys in COMPAT_RUNTIME_GROUPS.items():
            if any(is_mod_configured(mc_version, loader, mod_key, props) for mod_key in mod_keys):
                supported.append(group_name)
        targets[(mc_version, loader)] = supported
        mc_versions_set.add(mc_version)

    mc_versions = sorted(mc_versions_set, key=version_sort_key)
    return mc_versions, targets


def resolve_matrix(
    versions_dir: Path,
    event_name: str,
    input_mc: str,
    input_group: str,
    input_mods: str,
) -> list[dict[str, str]]:
    available_mc_versions, supported_groups = discover_supported_groups(versions_dir)
    if not available_mc_versions:
        raise ValueError(f"No Stonecutter targets found under '{versions_dir}/*/gradle.properties'.")

    if event_name == "workflow_dispatch" and input_mc and input_mc != "all":
        if input_mc not in available_mc_versions:
            raise ValueError(f"Unsupported mc_version: {input_mc}")
        mc_versions = [input_mc]
    else:
        mc_versions = available_mc_versions

    include: list[dict[str, str]] = []
    for mc in mc_versions:
        for loader in LOADER_ORDER:
            if (mc, loader) not in supported_groups:
                continue
            if event_name == "workflow_dispatch" and input_mods:
                include.append(
                    {
                        "mc_version": mc,
                        "loader": loader,
                        "compat_group": "custom",
                    }
                )
                continue
            for group in supported_groups[(mc, loader)]:
                if event_name == "workflow_dispatch" and input_group and input_group != "all":
                    if group != input_group:
                        continue
                include.append(
                    {
                        "mc_version": mc,
                        "loader": loader,
                        "compat_group": group,
                    }
                )

    if not include:
        raise ValueError("Resolved compat test matrix is empty.")

    return include


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--versions-dir",
        type=Path,
        default=Path("versions"),
        help="Path to the Stonecutter versions directory (default: versions)",
    )
    parser.add_argument(
        "--event-name",
        default=os.environ.get("EVENT_NAME", ""),
        help="GitHub Actions event name (default: $EVENT_NAME)",
    )
    parser.add_argument(
        "--mc-version",
        default=os.environ.get("INPUT_MC_VERSION", "all"),
        help="Target Minecraft version or 'all' (default: $INPUT_MC_VERSION)",
    )
    parser.add_argument(
        "--compat-group",
        default=os.environ.get("INPUT_COMPAT_GROUP", "all"),
        help="Target compat runtime group or 'all' (default: $INPUT_COMPAT_GROUP)",
    )
    parser.add_argument(
        "--compat-mods",
        default=os.environ.get("INPUT_COMPAT_MODS", ""),
        help="Optional comma-separated compat mod IDs (default: $INPUT_COMPAT_MODS)",
    )
    args = parser.parse_args()

    try:
        include = resolve_matrix(
            versions_dir=args.versions_dir,
            event_name=args.event_name.strip(),
            input_mc=args.mc_version.strip(),
            input_group=args.compat_group.strip(),
            input_mods=args.compat_mods.strip(),
        )
    except ValueError as exc:
        print(f"::error::{exc}", file=sys.stderr)
        return 1

    compact_json = json.dumps(include, separators=(",", ":"))
    github_output = os.environ.get("GITHUB_OUTPUT", "").strip()
    if github_output:
        with open(github_output, "a", encoding="utf-8") as fh:
            fh.write(f"matrix_include={compact_json}\n")
    else:
        print(json.dumps(include, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
