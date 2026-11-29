package com.min01.crypticfoes.api.animation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.joml.Vector3f;

import com.min01.crypticfoes.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;

//for animating none entities (block, item etc);
public interface IHierarchicalModel<T>
{
	public static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();
	
	public static final Vector3f ANIMATION_CURRENT_VECTOR_CACHE = new Vector3f();
	public static final Vector3f ANIMATION_PREV_VECTOR_CACHE = new Vector3f();

	ModelPart root();
	
	default void setupAnim(T object, float pAgeInTicks)
	{
		this.setupAnim(object, 0, 0, pAgeInTicks, 0, 0);
	}
	
	default void setupAnim(T object, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch)
	{
		
	}
	
	//if advanced one doesn't need;
	default void animate(AnimationState state, AnimationDefinition definition, float ageInTicks)
	{
		state.updateTime(ageInTicks, 1.0F);
		state.ifStarted(t ->
		{
			AdvancedKeyframeAnimations.animate(this.root(), definition, t.getAccumulatedTime(), 1.0F, ANIMATION_VECTOR_CACHE);
		});
	}

	default void animate(AdvancedAnimationState state, AnimationDefinition definition, float ageInTicks) 
	{
		state.updateTime(ageInTicks, 1.0F);
		state.setDefinition(definition);
		
		AnimationStateHolder stateHolder = state.getStateHolder();
		AdvancedAnimationState prevState = stateHolder.getPrevState();
		AdvancedAnimationState currentState = stateHolder.getCurrentState();

		if(prevState == null)
		{
			//normal animating;
			state.ifStarted(t ->
			{
				AdvancedKeyframeAnimations.animate(this.root(), definition, t.getAccumulatedTime(), 1.0F, ANIMATION_VECTOR_CACHE);
			});
		}
		else if(currentState == state)
		{
			animate(this, state, prevState, definition, state.getAccumulatedTime(), 1.0F);
		}
	}

    //IHierarchicalModel version of AdvancedKeyframeAnimations;
	public static void animate(IHierarchicalModel<?> model, AdvancedAnimationState state, AdvancedAnimationState prevState, AnimationDefinition definition, long accumulatedTime, float scale)
	{
		AnimationDefinition prevDefinition = prevState.getDefinition();
		Map<String, List<AnimationChannel>> boneAnimations = definition.boneAnimations();
		Map<String, List<AnimationChannel>> prevBoneAnimations = prevDefinition.boneAnimations();

		float time = Mth.clamp((state.getAccumulatedTime() / 1000.0F) / state.lerpSpeed, 0.0F, 1.0F);

		if(time >= 1.0F)
		{
			//lerp finished, normal animating;
			AdvancedKeyframeAnimations.animate(model.root(), definition, accumulatedTime, scale, ANIMATION_VECTOR_CACHE);
			return;
		}
		
	    float elapsed = AdvancedKeyframeAnimations.getElapsedSeconds(definition, accumulatedTime);
	    float prevElapsed;
	    float prevScale;
	    
		//limbSwing and limbSwingAmount is greater than zero (default is -1);
	    if(prevState.isWalkAnim())
	    {
	        prevElapsed = AdvancedKeyframeAnimations.getElapsedSeconds(prevDefinition, prevState.limbSwing);
	        prevScale = prevState.limbSwingAmount;
	    }
	    else
	    {
	        prevElapsed = AdvancedKeyframeAnimations.getElapsedSeconds(prevDefinition, prevState.getAccumulatedTime());
	        prevScale = 1.0F;
	    }

		for(String partName : boneAnimations.keySet()) 
		{
			animate(model.root(), partName, boneAnimations, prevBoneAnimations, elapsed, prevElapsed, scale, prevScale, time);
		}

		for(String partName : prevBoneAnimations.keySet())
		{
			//already done in first loop;
		    if(boneAnimations.containsKey(partName)) 
		    {
		    	continue;
		    }
		    animate(model.root(), partName, boneAnimations, prevBoneAnimations, elapsed, prevElapsed, scale, prevScale, time);
		}
	}
	
	//same one with AdvancedKeyframeAnimations;
	public static void animate(ModelPart root, String partName, Map<String, List<AnimationChannel>> boneAnimations, Map<String, List<AnimationChannel>> prevBoneAnimations, float elapsed, float prevElapsed, float scale, float prevScale, float time)
	{
		Optional<ModelPart> optional = AdvancedKeyframeAnimations.getAnyDescendantWithName(root, partName);
		if(optional.isEmpty())
		{
			return;
		}
		
		ModelPart part = optional.get();

		List<AnimationChannel> list = boneAnimations.getOrDefault(partName, List.of());
		List<AnimationChannel> prevList = prevBoneAnimations.getOrDefault(partName, List.of());

		for(AnimationChannel.Target target : AdvancedKeyframeAnimations.TARGETS)
		{
			AnimationChannel current = AdvancedKeyframeAnimations.getChannel(list, target);
			AnimationChannel prev = AdvancedKeyframeAnimations.getChannel(prevList, target);
			
			//no keyframes in this model part;
			if(current == null && prev == null)
			{
				continue;
			}

			//reset to zero;
			ANIMATION_CURRENT_VECTOR_CACHE.zero();
			ANIMATION_PREV_VECTOR_CACHE.zero();

			//find current one;
			if(current != null)
			{
				AdvancedKeyframeAnimations.sample(current, elapsed, scale, ANIMATION_CURRENT_VECTOR_CACHE);
			}

			//find previous one;
			if(prev != null)
			{
				AdvancedKeyframeAnimations.sample(prev, prevElapsed, prevScale, ANIMATION_PREV_VECTOR_CACHE);
			}

			//only for rotation
			if(target == AnimationChannel.Targets.ROTATION)
			{
				AdvancedKeyframeAnimations.lerpAngle(ANIMATION_PREV_VECTOR_CACHE, ANIMATION_CURRENT_VECTOR_CACHE, ANIMATION_PREV_VECTOR_CACHE, time);
			}
			else if(target == AnimationChannel.Targets.SCALE)
			{
				//no lerp if scale is zero for hide model part;
				if(ANIMATION_PREV_VECTOR_CACHE.x == 0.0F || ANIMATION_PREV_VECTOR_CACHE.y == 0.0F || ANIMATION_PREV_VECTOR_CACHE.z == 0.0F)
				{
					ANIMATION_PREV_VECTOR_CACHE.zero();
				}
			}
			else
			{
			    ANIMATION_PREV_VECTOR_CACHE.lerp(ANIMATION_CURRENT_VECTOR_CACHE, time);
			}
			target.apply(part, ANIMATION_PREV_VECTOR_CACHE);
		}
	}
}
