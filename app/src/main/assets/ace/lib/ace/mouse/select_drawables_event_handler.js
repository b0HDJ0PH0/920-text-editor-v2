define(function(require, exports, module) {
"use strict";
var dom = require("../lib/dom");
var event = require("../lib/event");
var MouseEvent = require("./mouse_event").MouseEvent;

var auchorRow = 0, auchorColumn = 0;
var diffX = 0, diffY = 0;
var lockedRow = -1, startClientY = 0;

function SelectDrawableEventHandler(defaultHandler, mouseHandler) {
    this.editor = mouseHandler.editor;
    var selectHandleDrawables = this.editor.renderer.$cursorLayer.selectHandleDrawables;

    event.addListener(selectHandleDrawables.selectHandleMid, "touchstart", function (e) {
        event.stopEvent(e);
        var rect = this.getBoundingClientRect();
        diffX = event.getClientX(e) - rect.left;
        diffY = event.getClientY(e) - rect.top;
        var lh = mouseHandler.editor.renderer.layerConfig.lineHeight;
        var mouseEvent = new MouseEvent(e, mouseHandler.editor, rect.left + rect.width / 2, rect.top - lh * 0.55);
        defaultHandler.mousedown(mouseEvent, true);
    });

    event.addListener(selectHandleDrawables.selectHandleMid, "touchmove", function (e) {
        event.stopEvent(e);
        var rect = this.getBoundingClientRect();
        var lh = mouseHandler.editor.renderer.layerConfig.lineHeight;
        var x = event.getClientX(e) - diffX + rect.width / 2;
        var y = event.getClientY(e) - diffY - lh * 0.55;
        mouseHandler.x = x;
        mouseHandler.y = y;
        mouseHandler.startSelect(false, false);
    });

    var onTouchStart = this.onTouchStart.bind(this);
    var onTouchMove = this.onTouchMove.bind(this);
    event.addListener(selectHandleDrawables.selectHandleLeft, "touchstart", onTouchStart);
    event.addListener(selectHandleDrawables.selectHandleLeft, "touchmove", onTouchMove);
    event.addListener(selectHandleDrawables.selectHandleRight, "touchstart", onTouchStart);
    event.addListener(selectHandleDrawables.selectHandleRight, "touchmove", onTouchMove);
}

(function () {
    this.onTouchStart = function (e) {
        event.stopEvent(e);
        var elem = e.target || e.srcElement;
        var rect = elem.getBoundingClientRect();
        diffX = event.getClientX(e) - rect.left;
        diffY = event.getClientY(e) - rect.top;
        startClientY = event.getClientY(e);
        var selection = this.editor.selection;
        var range = selection.getRange();
        var isRight = dom.hasCssClass(elem, "ace_r_select_handle");
        if (isRight) {
            auchorRow = range.start.row;
            auchorColumn = range.start.column;
            lockedRow = range.end.row;
        } else {
            auchorRow = range.end.row;
            auchorColumn = range.end.column;
            lockedRow = range.start.row;
        }
    };

    this.onTouchMove = function (e) {
        event.stopEvent(e);
        var elem = e.target || e.srcElement;
        var rect = elem.getBoundingClientRect();
        var lh = this.editor.renderer.layerConfig.lineHeight;
        var isRight = dom.hasCssClass(elem, "ace_r_select_handle");
        var cy = event.getClientY(e);
        var x = event.getClientX(e) - diffX + (isRight ? rect.width * 0.15 : rect.width * 0.85);
        var y = cy - diffY - lh * 0.55;
        var pos = this.editor.renderer.screenToTextCoordinates(x, y);

        if (lockedRow >= 0 && Math.abs(cy - startClientY) < lh * 0.48) {
            pos.row = lockedRow;
            var lineLen = this.editor.session.getLine(lockedRow).length;
            if (pos.column > lineLen) pos.column = lineLen;
        } else {
            lockedRow = pos.row;
            startClientY = cy;
        }

        this.editor.$blockScrolling++;
        this.editor.selection.setSelectionAnchor(auchorRow, auchorColumn);
        this.editor.selection.selectToPosition(pos);
        this.editor.$blockScrolling--;
        this.editor.renderer.scrollCursorIntoView();
    };
}).call(SelectDrawableEventHandler.prototype);

exports.SelectDrawableEventHandler = SelectDrawableEventHandler;
});
