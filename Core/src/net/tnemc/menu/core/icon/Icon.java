package net.tnemc.menu.core.icon;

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

import net.tnemc.item.AbstractItemStack;
import net.tnemc.menu.core.compatibility.MenuPlayer;
import net.tnemc.menu.core.context.MenuContext;
import net.tnemc.menu.core.constraints.ConstraintHolder;
import net.tnemc.menu.core.handlers.MenuClickHandler;
import net.tnemc.menu.core.icon.action.ActionType;
import net.tnemc.menu.core.icon.action.IconAction;
import net.tnemc.menu.core.icon.constraints.IconStringConstraints;
import net.tnemc.menu.core.utils.SlotPos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Icon
 *
 * @author creatorfromhell
 * @since 1.5.0.0
 */
public class Icon implements ConstraintHolder {

  protected final List<IconAction> actions = new LinkedList<>();

  protected final Map<String, String> constraints = new HashMap<>();

  protected final AbstractItemStack<?> item;
  protected final Function<MenuPlayer, AbstractItemStack<?>> itemProvider;
  protected Function<MenuContext, AbstractItemStack<?>> contextItemProvider;
  protected Function<MenuContext, Boolean> visibility = context -> true;
  protected int slot;
  protected boolean pdcApplicaton = true;
  protected Consumer<MenuClickHandler> click;

  public Icon(@NotNull final AbstractItemStack<?> item, @Nullable final Function<MenuPlayer, AbstractItemStack<?>> itemProvider) {

    this.item = item;
    this.itemProvider = itemProvider;
  }

  public List<IconAction> getActions() {

    return actions;
  }

  public void addAction(final IconAction action) {

    actions.add(action);
  }

  public boolean onClick(final MenuClickHandler handler) {

    //Permission check.
    final String permission = getConstraint(IconStringConstraints.ICON_PERMISSION);
    if(!permission.isEmpty() && !handler.player().hasPermission(permission)) {

      return false;
    }

    if(click != null) {
      click.accept(handler);
    }

    for(final IconAction action : actions) {

      if(!action.getType().equals(ActionType.ANY) && !action.getType().equals(handler.action())) {

        continue;
      }

      action.onClick(handler);

      if(!action.continueOther()) {
        break;
      }
    }

    //Send message if applicable to menu user.
    final String message = getConstraint(IconStringConstraints.ICON_MESSAGE);
    if(!message.isEmpty()) {
      handler.player().message(message);
    }
    return true;
  }

  public AbstractItemStack<?> getItem(@NotNull final MenuContext context) {

    if(contextItemProvider != null) {

      return contextItemProvider.apply(context);
    }
    return getItem(context.player());
  }

  public boolean isVisible(@NotNull final MenuContext context) {

    return visibility == null || Boolean.TRUE.equals(visibility.apply(context));
  }

  public void setContextItemProvider(@Nullable final Function<MenuContext, AbstractItemStack<?>> provider) {

    this.contextItemProvider = provider;
  }

  public void setVisibility(@Nullable final Function<MenuContext, Boolean> visibility) {

    this.visibility = visibility;
  }

  public AbstractItemStack<?> getItem(@Nullable final MenuPlayer player) {

    if(player != null && itemProvider != null) {

      return itemProvider.apply(player);
    }
    return item;
  }

  public int slot() {

    return slot;
  }

  public void setSlot(final int slot) {

    this.slot = slot;
  }

  public void setSlot(final SlotPos slotPos) {

    this.slot = slotPos.slot();
  }

  public boolean pdcApplicaton() {

    return pdcApplicaton;
  }

  public void pdcApplicaton(final boolean pdcApplicaton) {

    this.pdcApplicaton = pdcApplicaton;
  }

  @Override
  public Map<String, String> constraints() {

    return constraints;
  }

  public Consumer<MenuClickHandler> getClick() {

    return click;
  }

  public void setClick(final Consumer<MenuClickHandler> click) {

    this.click = click;
  }
}