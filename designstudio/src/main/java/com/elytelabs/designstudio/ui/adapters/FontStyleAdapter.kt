package com.elytelabs.designstudio.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.LruCache
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.elytelabs.designstudio.R
import com.elytelabs.designstudio.monetization.ItemLockProvider
import com.elytelabs.designstudio.monetization.LockableItem

class FontStyleAdapter(private val context: Context)
    : RecyclerView.Adapter<FontStyleAdapter.ViewHolder>() {

    private var fonts: List<Int> = emptyList()
    private var previewText: String? = null
    private var selectedFontResId: Int? = null
    private var selectedPosition: Int = -1
    private var accentColor: Int? = null
    private var onFontClickListener: ((Int) -> Unit)? = null
    private var lockProvider: ItemLockProvider? = null
    private var onLockedItemClickListener: ((LockableItem.Font, unlock: () -> Unit) -> Unit)? = null
    private val typefaceCache = LruCache<Int, Typeface>(20)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.font_item_text, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val fontRes = fonts.getOrNull(position) ?: return

        var typeface = typefaceCache.get(fontRes)
        if (typeface == null) {
            typeface = if (fontRes != 0) {
                try {
                    ResourcesCompat.getFont(context, fontRes) ?: Typeface.DEFAULT
                } catch (_: Exception) {
                    Typeface.DEFAULT
                }
            } else {
                Typeface.DEFAULT
            }
            typefaceCache.put(fontRes, typeface)
        }

        holder.textView.typeface = typeface ?: Typeface.DEFAULT

        val displayText = if (!previewText.isNullOrEmpty()) {
            val text = previewText!!.trim()
            if (text.length > 14) {
                val words = text.split(Regex("\\s+"))
                if (words.size >= 2) {
                    "${words[0]} ${words[1]}"
                } else {
                    text.take(12)
                }
            } else {
                text
            }
        } else {
            context.getString(R.string.ds_sample_text)
        }

        holder.textView.text = displayText

        val isLocked = lockProvider?.isFontLocked(fontRes) == true
        holder.ivFontLockBadge.visibility = if (isLocked) View.VISIBLE else View.GONE

        val isSelected = !isLocked && (position == selectedPosition || (selectedPosition == -1 && (position == 0 || selectedFontResId == fontRes)))
        if (isSelected) {
            holder.selectedOverlay.visibility = View.VISIBLE
            val ringColor = accentColor ?: "#6366F1".toColorInt()
            val density = holder.itemView.resources.displayMetrics.density
            val strokePx = (2f * density).toInt().coerceAtLeast(1)
            (holder.selectedOverlay.background?.mutate() as? GradientDrawable)?.let {
                it.setStroke(strokePx, ringColor)
                it.setColor(ColorUtils.setAlphaComponent(ringColor, 18))
            }
        } else {
            holder.selectedOverlay.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            val pos = fonts.indexOf(fontRes)
            val targetPos = if (pos != -1) pos else holder.bindingAdapterPosition
            if (isLocked) {
                onLockedItemClickListener?.invoke(LockableItem.Font(fontRes)) {
                    selectedPosition = if (pos != -1) pos else targetPos
                    selectedFontResId = fontRes
                    notifyItemRangeChanged(0, itemCount)
                    onFontClickListener?.invoke(fontRes)
                }
            } else {
                selectedPosition = targetPos
                selectedFontResId = fontRes
                notifyItemRangeChanged(0, itemCount)
                onFontClickListener?.invoke(fontRes)
            }
        }
    }

    override fun getItemCount(): Int = fonts.size

    @SuppressLint("NotifyDataSetChanged")
    fun setFonts(font: List<Int>) {
        this.fonts = font
        val target = selectedFontResId ?: fonts.firstOrNull()
        this.selectedPosition = if (target != null) fonts.indexOf(target) else -1
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setPreviewText(text: String?) {
        this.previewText = text
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setSelectedFont(fontResId: Int?) {
        this.selectedFontResId = fontResId
        val target = fontResId ?: fonts.firstOrNull()
        this.selectedPosition = if (target != null) fonts.indexOf(target) else -1
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setAccentColor(color: Int) {
        this.accentColor = color
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setLockProvider(provider: ItemLockProvider?) {
        this.lockProvider = provider
        notifyDataSetChanged()
    }

    fun setOnLockedItemClickListener(listener: (LockableItem.Font, unlock: () -> Unit) -> Unit) {
        this.onLockedItemClickListener = listener
    }

    fun setOnFontClickListener(listener: (Int) -> Unit) {
        this.onFontClickListener = listener
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(R.id.textView)
        val selectedOverlay: View = itemView.findViewById(R.id.selectedOverlay)
        val ivFontLockBadge: ImageView = itemView.findViewById(R.id.ivFontLockBadge)
    }
}
