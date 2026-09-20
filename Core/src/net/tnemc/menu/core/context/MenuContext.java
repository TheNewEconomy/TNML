package net.tnemc.menu.core.context;

/*
 * The New Menu Library
 * Copyright (C) 2022 - 2026 Daniel "creatorfromhell" Vidmar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

import net.tnemc.menu.core.Menu;
import net.tnemc.menu.core.Page;
import net.tnemc.menu.core.compatibility.MenuPlayer;
import net.tnemc.menu.core.session.DataKey;
import net.tnemc.menu.core.session.SessionData;
import net.tnemc.menu.core.viewer.MenuViewer;

import java.util.Optional;

/**
 * MenuViewer
 *
 * @author creatorfromhell
 * @since 1.5.0.0
 */
public final class MenuContext {
  private final MenuPlayer player;
  private final MenuViewer viewer;
  private final Menu menu;
  private final Page page;
  private final int pageIndex;
  private final SessionData data;

  private MenuContext(final MenuPlayer player, final MenuViewer viewer, final Menu menu, final Page page,
                      final int pageIndex, final SessionData data) {
    this.player = player;
    this.viewer = viewer;
    this.menu = menu;
    this.page = page;
    this.pageIndex = pageIndex;
    this.data = data;
  }

  public static MenuContext of(final MenuPlayer player, final Menu menu, final int pageIndex) {

    final Page page = menu.getPages().get(pageIndex);
    final MenuViewer viewer = player.viewer().orElseThrow(() ->new IllegalStateException("MenuContext requires an active MenuViewer. Open menus through PlayerInventory#openMenu."));
    return new MenuContext(player, viewer, menu, page, pageIndex, viewer.data());
  }

  public MenuPlayer player() {

    return player;
  }

  public MenuViewer viewer() {

    return viewer;
  }

  public Menu menu() {

    return menu;
  }

  public Page page() {

    return page;
  }

  public int pageIndex() {

    return pageIndex;
  }

  public SessionData data() {

    return data;
  }

  public <T> Optional<T> data(final DataKey<T> key) {

    return data.get(key);
  }

  /**
   * Refreshes a specific slot in the menu for the current viewer. If the icon in the specified slot
   * is not visible or does not exist, no update occurs. Otherwise, it updates the slot with
   * the item provided by the associated icon.
   *
   * @param slot The slot number to refresh in the viewer's menu.
   */
  public void refreshSlot(final int slot) {

    final net.tnemc.menu.core.icon.Icon icon = page.getIcons().get(slot);
    if(icon == null || !icon.isVisible(this)) {

      return;
    }
    player.inventory().updateInventory(slot, icon.getItem(this));
  }

  /**
   * Refreshes the specified slot in the viewer's menu based on the given icon.
   * If the icon is visible and non-null, the slot will be updated using the item
   * provided by the icon.
   *
   * @param icon The icon representing the item and slot to be refreshed. If the icon is null
   *             or not visible in the current context, no action will be taken.
   */
  public void refreshSlot(final net.tnemc.menu.core.icon.Icon icon) {

    if(icon != null && icon.isVisible(this)) {

      player.inventory().updateInventory(icon.slot(), icon.getItem(this));
    }
  }

  /**
   * Refreshes the current page in the menu for the associated player.
   * This will reopen the menu and load the current page index,
   * effectively applying any updates or changes to the page layout or content.
   */
  public void refreshPage() {

    player.inventory().openMenu(player, menu, pageIndex);
  }
}
