from site_model import Page

RECIPE_PAGES = {
    "Crafting Recipes": ["crafting_shaped", "crafting_shapeless"],
    "Smelting Recipes": ["smelting", "blasting", "smoking", "campfire_cooking"],
    "Stonecutting Recipes": ["stonecutting"],
}


def recipe_page(ctx, recipes):
    by_result = {}
    for r in sorted(recipes, key=lambda r: (r["result"], r["file"])):
        by_result.setdefault(r["result"], []).append(r)
    lines = [f"{len(recipes)} recipes. Generated from the mod's files (Java Edition).", ""]
    for result, group in by_result.items():
        lines += [f"## {result}" + (" `Beta`" if all(r["beta"] for r in group) else ""), ""]
        for r in group:
            lines += ctx.recipe(r)
    return "\n".join(lines)


def pages(ctx):
    out = [Page("Recipes", f"All {len(ctx.data['recipes'])} recipes added by ExtraBiomes, by how they're made.")]
    for i, (name, types) in enumerate(RECIPE_PAGES.items()):
        subset = [r for r in ctx.data["recipes"] if r["type"] in types]
        out.append(Page(name, recipe_page(ctx, subset), "Recipes", order=i))
    return out
